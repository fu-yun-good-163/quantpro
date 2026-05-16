@echo off
setlocal "targetDir=D:\codeware\tmp_exe\node\project\quantpro\pages\profile"
echo ========================================
echo 正在批量修改页面主题为蓝白色...
echo ========================================

:: 修改 profit-detail.vue
powershell -Command "(Get-Content '%targetDir%\assets\profit-detail.vue') -Raw | ForEach-Object { $_ -replace '#1a1a2e', 'linear-gradient(180deg, #e6f7ff 0%%, #f5f7fa 100%%)' -replace 'background: #1a1a2e', 'background: linear-gradient(180deg, #e6f7ff 0%%, #f5f7fa 100%%)' -replace 'background: #1a1a2e', 'background: linear-gradient(180deg, #e6f7ff 0%%, #f5f7fa 100%%)' -replace '#fff', '#333' -replace 'rgba\(255,255,255,0.08\)', '#e8e8e8' -replace 'rgba\(255,255,255,0.06\)', '#f0f0f0' -replace '#888', '#666' -replace '#ccc', '#333' | Set-Content -Path '%targetDir%\assets\profit-detail.vue'"

:: 修改 rank.vue
powershell -Command "(Get-Content '%targetDir%\assets\rank.vue') -Raw | ForEach-Object { $_ -replace '#1a1a2e', 'linear-gradient(180deg, #e6f7ff 0%%, #f5f7fa 100%%)' -replace '#fff', '#333' -replace 'rgba\(255,255,255,0.06\)', '#e8e8e8' -replace '#888', '#666' -replace '#ccc', '#333' -replace '#f0b429', '#1890ff' | Set-Content -Path '%targetDir%\assets\rank.vue'"

:: 修改 stoploss.vue - 已经是蓝白色主题，跳过

:: 修改 trade-records.vue
powershell -Command "(Get-Content '%targetDir%\assets\trade-records.vue') -Raw | ForEach-Object { $_ -replace '#1a1a2e', 'linear-gradient(180deg, #e6f7ff 0%%, #f5f7fa 100%%)' -replace '#fff', '#333' -replace 'rgba\(255,255,255,0.08\)', '#e8e8e8' -replace '#888', '#666' -replace '#ccc', '#333' -replace '#f0b429', '#1890ff' -replace '#1e3a5f', '#ffffff' -replace '#252545', '#ffffff' -replace 'rgba\(255,255,255,0.06\)', '#f0f0f0' | Set-Content -Path '%targetDir%\assets\trade-records.vue'"

:: 修改 risk-control.vue
powershell -Command "(Get-Content '%targetDir%\strategy\risk-control.vue') -Raw | ForEach-Object { $_ -replace '#1a1a2e', 'linear-gradient(180deg, #e6f7ff 0%%, #f5f7fa 100%%)' -replace '#fff', '#333' -replace '#1e2340', '#ffffff' -replace 'rgba\(255,255,255,0.08\)', '#e8e8e8' -replace '#888', '#666' -replace '#ccc', '#333' -replace 'rgba\(255,255,255,0.06\)', '#e8e8e8' -replace 'rgba\(255,255,255,0.12\)', '#e8e8e8' -replace '#f0b429', '#1890ff' -replace '#1e2340', '#ffffff' -replace 'rgba\(255,255,255,0.1\)', 'rgba(24,144,255,0.1)' | Set-Content -Path '%targetDir%\strategy\risk-control.vue'"

:: 修改 add-api.vue
powershell -Command "(Get-Content '%targetDir%\strategy\add-api.vue') -Raw | ForEach-Object { $_ -replace '#1a1a2e', 'linear-gradient(180deg, #e6f7ff 0%%, #f5f7fa 100%%)' -replace '#fff', '#333' -replace '#252545', '#ffffff' -replace 'rgba\(255,255,255,0.04\)', '#f5f5f5' -replace 'rgba\(255,255,255,0.08\)', '#e8e8e8' -replace 'rgba\(255,255,255,0.06\)', '#e8e8e8' -replace '#f0b429', '#1890ff' -replace 'rgba\(255,255,255,0.08\)', 'rgba(24,144,255,0.08)' -replace '#fff', '#333' -replace 'rgba\(255,255,255,0.1\)', '#e6f7ff' | Set-Content -Path '%targetDir%\strategy\add-api.vue'"

:: 修改 kyc.vue
powershell -Command "(Get-Content '%targetDir%\account\kyc.vue') -Raw | ForEach-Object { $_ -replace '#1a1a2e', 'linear-gradient(180deg, #e6f7ff 0%%, #f5f7fa 100%%)' -replace '#fff', '#333' -replace '#252545', '#ffffff' -replace 'rgba\(255,255,255,0.06\)', '#e8e8e8' -replace '#888', '#666' -replace '#ccc', '#333' -replace '#1a1a2e', 'linear-gradient(180deg, #e6f7ff 0%%, #f5f7fa 100%%)' -replace '#f0b429', '#1890ff' -replace '#f0b429', '#1890ff' | Set-Content -Path '%targetDir%\account\kyc.vue'"

:: 修改 login.vue
powershell -Command "(Get-Content '%targetDir%\account\login.vue') -Raw | ForEach-Object { $_ -replace '#1a1a2e', 'linear-gradient(180deg, #e6f7ff 0%%, #f5f7fa 100%%)' -replace '#fff', '#333' -replace '#252545', '#ffffff' -replace 'rgba\(255,255,255,0.05\)', '#f0f0f0' -replace 'rgba\(255,255,255,0.08\)', '#e8e8e8' -replace '#888', '#666' -replace '#ccc', '#333' -replace '#f0b429', '#1890ff' -replace '#f0b429', '#1890ff' | Set-Content -Path '%targetDir%\account\login.vue'"

echo ========================================
echo 主题修改完成！
echo ========================================
pause
