# Ezan Vakti: Kur'an & Tefsir — Resmi IslamHouse / QuranEnc / HadeethEnc Veri Guncelleme Scripti
# Her yeni uygulama surumunden once calistirilarak en guncel resmi veriler indirilir.
# Kaynaklar:
# - QuranEnc (turkish_shahin v1.0.1 & turkish_mokhtasar v1.1.0): https://quranenc.com
# - HadeethEnc (Turkce Hadisler): https://hadeethenc.com

$ErrorActionPreference = "Stop"
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

$outDir = Join-Path $PSScriptRoot "..\composeApp\src\commonMain\composeResources\files"
if (!(Test-Path $outDir)) {
    New-Item -ItemType Directory -Path $outDir -Force | Out-Null
}

function Clean-Field([string]$s) {
    if ($null -eq $s) { return "" }
    return $s.Replace("`t", " ").Replace("`r`n", "\n").Replace("`n", "\n").Replace("`r", "")
}

Write-Host "[1/2] QuranEnc (114 Sure: Arapca + Dr. Ali Ozek Meali + el-Muhtasar Tefsiri) indiriliyor..."
$quranOut = Join-Path $outDir "quran_complete_tr.tsv"
$quranLines = New-Object System.Collections.Generic.List[string]

$pool = [runspacefactory]::CreateRunspacePool(1, 8)
$pool.Open()
$jobs = @()

for ($s = 1; $s -le 114; $s++) {
    $ps = [powershell]::Create()
    $ps.RunspacePool = $pool
    [void]$ps.AddScript({
        param($suraNum)
        [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
        $wc = New-Object System.Net.WebClient
        $wc.Encoding = [System.Text.Encoding]::UTF8
        $shahinJson = $wc.DownloadString("https://quranenc.com/api/v1/translation/sura/turkish_shahin/$suraNum")
        $mokhtasarJson = $wc.DownloadString("https://quranenc.com/api/v1/translation/sura/turkish_mokhtasar/$suraNum")
        $wc.Dispose()
        return [pscustomobject]@{
            Sura = $suraNum
            Shahin = $shahinJson
            Mokhtasar = $mokhtasarJson
        }
    }).AddArgument($s)
    $jobs += [pscustomobject]@{ Pipe = $ps; Handle = $ps.BeginInvoke() }
}

$results = @()
foreach ($job in $jobs) {
    $results += $job.Pipe.EndInvoke($job.Handle)
    $job.Pipe.Dispose()
}
$pool.Close()
$pool.Dispose()

$sorted = $results | Sort-Object Sura
foreach ($item in $sorted) {
    $shahinObj = $item.Shahin | ConvertFrom-Json
    $mokhObj = $item.Mokhtasar | ConvertFrom-Json
    $mokhByAya = @{}
    foreach ($m in $mokhObj.result) {
        $mokhByAya[[string]$m.aya] = [string]$m.translation
    }
    foreach ($a in $shahinObj.result) {
        $ayaKey = [string]$a.aya
        $tefsir = if ($mokhByAya.ContainsKey($ayaKey)) { $mokhByAya[$ayaKey] } else { "" }
        $line = @(
            (Clean-Field $a.id),
            (Clean-Field $a.sura),
            (Clean-Field $a.aya),
            (Clean-Field $a.arabic_text),
            (Clean-Field $a.translation),
            (Clean-Field $tefsir)
        ) -join "`t"
        $quranLines.Add($line)
    }
}

[System.IO.File]::WriteAllLines($quranOut, $quranLines, (New-Object System.Text.UTF8Encoding($false)))
Write-Host "QuranEnc tamamlandi: $($quranLines.Count) ayet -> $quranOut"

Write-Host "[2/2] HadeethEnc Turkce hadisler indiriliyor..."
$hadeethOut = Join-Path $outDir "hadeethenc_tr.tsv"
$wcRoot = New-Object System.Net.WebClient
$wcRoot.Encoding = [System.Text.Encoding]::UTF8
$rootsJson = $wcRoot.DownloadString("https://hadeethenc.com/api/v1/categories/roots/?language=tr")
$roots = $rootsJson | ConvertFrom-Json

$hadithRefs = New-Object System.Collections.Generic.List[object]
$seenIds = New-Object System.Collections.Generic.HashSet[string]

foreach ($cat in $roots) {
    try {
        $listJson = $wcRoot.DownloadString("https://hadeethenc.com/api/v1/hadeeths/list/?language=tr&category_id=$($cat.id)&page=1&per_page=25")
        $listObj = $listJson | ConvertFrom-Json
        foreach ($h in $listObj.data) {
            $hid = [string]$h.id
            if ($seenIds.Add($hid)) {
                $hadithRefs.Add([pscustomobject]@{
                    Id = $hid
                    Category = [string]$cat.title
                })
            }
        }
    } catch {
        Write-Warning "Kategori $($cat.id) alinamadi: $_"
    }
}
$wcRoot.Dispose()

Write-Host "Toplam $($hadithRefs.Count) benzersiz hadis detayi indiriliyor..."
$hPool = [runspacefactory]::CreateRunspacePool(1, 8)
$hPool.Open()
$hJobs = @()

foreach ($ref in $hadithRefs) {
    $ps = [powershell]::Create()
    $ps.RunspacePool = $hPool
    [void]$ps.AddScript({
        param($hid, $catTitle)
        [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
        try {
            $wc = New-Object System.Net.WebClient
            $wc.Encoding = [System.Text.Encoding]::UTF8
            $json = $wc.DownloadString("https://hadeethenc.com/api/v1/hadeeths/one/?language=tr&id=$hid")
            $wc.Dispose()
            return [pscustomobject]@{ Id = $hid; Category = $catTitle; Json = $json }
        } catch {
            return $null
        }
    }).AddArgument($ref.Id).AddArgument($ref.Category)
    $hJobs += [pscustomobject]@{ Pipe = $ps; Handle = $ps.BeginInvoke() }
}

$hadithLines = New-Object System.Collections.Generic.List[string]
foreach ($job in $hJobs) {
    $res = $job.Pipe.EndInvoke($job.Handle)
    $job.Pipe.Dispose()
    if ($null -eq $res -or [string]::IsNullOrWhiteSpace($res.Json)) { continue }
    $obj = $res.Json | ConvertFrom-Json
    if ([string]::IsNullOrWhiteSpace($obj.hadeeth)) { continue }
    $line = @(
        (Clean-Field $obj.id),
        (Clean-Field $res.Category),
        (Clean-Field $obj.title),
        (Clean-Field $obj.hadeeth_ar),
        (Clean-Field $obj.hadeeth),
        (Clean-Field $obj.explanation),
        (Clean-Field $obj.attribution),
        (Clean-Field $obj.grade)
    ) -join "`t"
    $hadithLines.Add($line)
}
$hPool.Close()
$hPool.Dispose()

[System.IO.File]::WriteAllLines($hadeethOut, $hadithLines, (New-Object System.Text.UTF8Encoding($false)))
Write-Host "HadeethEnc tamamlandi: $($hadithLines.Count) hadis -> $hadeethOut"
