param(
    [Parameter(Mandatory=$true)]
    [ValidateSet("legacy", "modern")]
    [string]$Mode,
    [int]$Requests = 60
)

$url = "http://localhost:8081/api/v1/reports/$Mode"
Write-Host "`nFiring $Requests concurrent requests against [$Mode] -> $url ..." -ForegroundColor Cyan

# Warm up JVM & connection pool
Invoke-RestMethod -Uri $url -Method Get | Out-Null

Add-Type -AssemblyName System.Net.Http
$client = New-Object System.Net.Http.HttpClient
$client.Timeout = [TimeSpan]::FromMinutes(2)

$sw = [System.Diagnostics.Stopwatch]::StartNew()
$tasks = 1..$Requests | ForEach-Object { $client.GetStringAsync($url) }
[System.Threading.Tasks.Task]::WaitAll($tasks)
$sw.Stop()

$sampleJson = $tasks[0].Result | ConvertFrom-Json
$sampleThread = $sampleJson[0].threadInfo
$totalSec = [math]::Round($sw.Elapsed.TotalSeconds, 2)
$rps = [math]::Round($Requests / $sw.Elapsed.TotalSeconds, 2)

$client.Dispose()

Write-Host "--- [$($Mode.ToUpper())] Benchmark Results ---" -ForegroundColor Green
[PSCustomObject]@{
    Mode          = $Mode.ToUpper()
    TotalRequests = $Requests
    TotalTimeSec  = "$totalSec s"
    ThroughputRPS = "$rps req/s"
    SampleThread  = $sampleThread
} | Format-List
