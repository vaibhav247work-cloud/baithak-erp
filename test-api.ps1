$ErrorActionPreference = "Continue"
$base = "http://localhost:8080"

Write-Host "=== 1. LOGIN ==="
try {
    $loginBody = '{"email":"admin@baithak.com","password":"Admin@123"}'
    $login = Invoke-RestMethod -Uri "$base/api/auth/login" -Method POST -ContentType "application/json" -Body $loginBody
    $token = $login.data.access_token
    Write-Host "LOGIN OK, token prefix: $($token.Substring(0, [Math]::Min(30, $token.Length)))..."
} catch {
    Write-Host "LOGIN FAILED: $($_.Exception.Message)"
    $stream = $_.Exception.Response.GetResponseStream()
    if ($stream) {
        $reader = New-Object System.IO.StreamReader($stream)
        Write-Host "Response: $($reader.ReadToEnd())"
    }
    exit 1
}

$headers = @{ "Authorization" = "Bearer $token"; "Content-Type" = "application/json" }

Write-Host "`n=== 2. CREATE VENDOR ==="
try {
    $vendorBody = '{"vendor_name":"ABC Supplies","contact_person":"Ramesh","email":"ramesh@abc.com","mobile":"9876543210","address":"Pune"}'
    $vendor = Invoke-RestMethod -Uri "$base/api/vendors" -Method POST -Headers $headers -Body $vendorBody
    Write-Host "VENDOR: $($vendor.data.vendor_id) - $($vendor.data.vendor_name)"
} catch {
    Write-Host "VENDOR FAILED: $($_.Exception.Message)"
    $stream = $_.Exception.Response.GetResponseStream()
    if ($stream) { $reader = New-Object System.IO.StreamReader($stream); Write-Host "Response: $($reader.ReadToEnd())" }
}

Write-Host "`n=== 3. LIST VENDORS ==="
try {
    $vendors = Invoke-RestMethod -Uri "$base/api/vendors" -Method GET -Headers $headers
    Write-Host "VENDORS COUNT: $($vendors.data.Count)"
} catch {
    Write-Host "LIST VENDORS FAILED: $($_.Exception.Message)"
}

Write-Host "`n=== 4. CREATE INVENTORY ITEM ==="
try {
    $itemBody = '{"item_name":"Notebook","item_code":"NB001","item_type":"STOCK","category":"Stationery","unit":"PCS","sadsya_price":50.00,"vendor_price":35.00}'
    $item = Invoke-RestMethod -Uri "$base/api/inventory/items" -Method POST -Headers $headers -Body $itemBody
    Write-Host "ITEM: $($item.data.item_id) - $($item.data.item_name), qty=$($item.data.quantity_on_hand)"
} catch {
    Write-Host "ITEM FAILED: $($_.Exception.Message)"
    $stream = $_.Exception.Response.GetResponseStream()
    if ($stream) { $reader = New-Object System.IO.StreamReader($stream); Write-Host "Response: $($reader.ReadToEnd())" }
}

Write-Host "`n=== 5. LIST ITEMS ==="
try {
    $items = Invoke-RestMethod -Uri "$base/api/inventory/items" -Method GET -Headers $headers
    Write-Host "ITEMS COUNT: $($items.data.Count)"
} catch {
    Write-Host "LIST ITEMS FAILED: $($_.Exception.Message)"
}

Write-Host "`n=== 6. CREATE BAITHAKROOM ==="
try {
    $roomBody = '{"room_name":"Main Hall","district":"Pune","taluka":"Haveli","village":"Kothrud","capacity":100}'
    $room = Invoke-RestMethod -Uri "$base/api/baithakrooms" -Method POST -Headers $headers -Body $roomBody
    Write-Host "ROOM: $($room.data | ConvertTo-Json -Depth 2 -Compress)"
} catch {
    Write-Host "ROOM FAILED: $($_.Exception.Message)"
    $stream = $_.Exception.Response.GetResponseStream()
    if ($stream) { $reader = New-Object System.IO.StreamReader($stream); Write-Host "Response: $($reader.ReadToEnd())" }
}

Write-Host "`n=== 7. CREATE BAITHAK ==="
try {
    $baithakBody = '{"baithak_name":"Pune Central","baithak_code":"PC001","baithak_type":"BAL","baithakroom_id":1,"district":"Pune","taluka":"Haveli","village":"Kothrud"}'
    $baithak = Invoke-RestMethod -Uri "$base/api/baithaks" -Method POST -Headers $headers -Body $baithakBody
    Write-Host "BAITHAK: $($baithak.data | ConvertTo-Json -Depth 2 -Compress)"
} catch {
    Write-Host "BAITHAK FAILED: $($_.Exception.Message)"
    $stream = $_.Exception.Response.GetResponseStream()
    if ($stream) { $reader = New-Object System.IO.StreamReader($stream); Write-Host "Response: $($reader.ReadToEnd())" }
}

Write-Host "`n=== 8. CREATE PO ==="
try {
    $poBody = '{"vendor_id":1,"order_date":"2026-02-16","expected_delivery_date":"2026-02-20","remarks":"Test PO","items":[{"item_id":1,"quantity":100,"unit_price":35.00}]}'
    $po = Invoke-RestMethod -Uri "$base/api/purchase-orders" -Method POST -Headers $headers -Body $poBody
    Write-Host "PO: $($po.data | ConvertTo-Json -Depth 2 -Compress)"
} catch {
    Write-Host "PO FAILED: $($_.Exception.Message)"
    $stream = $_.Exception.Response.GetResponseStream()
    if ($stream) { $reader = New-Object System.IO.StreamReader($stream); Write-Host "Response: $($reader.ReadToEnd())" }
}

Write-Host "`n=== 9. RECEIVE PO ==="
try {
    $recv = Invoke-RestMethod -Uri "$base/api/purchase-orders/1/receive" -Method PATCH -Headers $headers
    Write-Host "PO RECEIVE: $($recv.message)"
} catch {
    Write-Host "PO RECEIVE FAILED: $($_.Exception.Message)"
    $stream = $_.Exception.Response.GetResponseStream()
    if ($stream) { $reader = New-Object System.IO.StreamReader($stream); Write-Host "Response: $($reader.ReadToEnd())" }
}

Write-Host "`n=== 10. CHECK INVENTORY AFTER RECEIVE ==="
try {
    $items2 = Invoke-RestMethod -Uri "$base/api/inventory/items" -Method GET -Headers $headers
    foreach ($i in $items2.data) { Write-Host "  $($i.item_name): qty=$($i.quantity_on_hand)" }
} catch {
    Write-Host "ITEMS FAILED: $($_.Exception.Message)"
}

Write-Host "`n=== 11. ACTUATOR HEALTH ==="
try {
    $health = Invoke-RestMethod -Uri "$base/actuator/health" -Method GET
    Write-Host "HEALTH: $($health.status)"
} catch {
    Write-Host "HEALTH FAILED: $($_.Exception.Message)"
}

Write-Host "`n=== ALL TESTS COMPLETE ==="
