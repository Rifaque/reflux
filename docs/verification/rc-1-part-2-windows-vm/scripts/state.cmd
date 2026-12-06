@rem Writes the state of the installation to %1.
call Q:\common.cmd
echo --- state %DATE% %TIME% >> %1
if exist "%APP%\Reflux.exe" (echo app: %APP% present >> %1) else (echo app: absent >> %1)
if exist "%APP%" (dir /b "%APP%" >> %1 2>&1)
if exist "%DATA%" (echo data: present >> %1 & dir /s /b "%DATA%" >> %1 2>&1) else (echo data: absent >> %1)
reg query "%KEY%" /v DisplayName >> %1 2>&1
reg query "%KEY%" /v DisplayVersion >> %1 2>&1
reg query "%KEY%" /v Publisher >> %1 2>&1
reg query "%KEY%" /v "Inno Setup: App Path" >> %1 2>&1
dir /b /s "%SM%\*Reflux*" >> %1 2>&1
dir /b "%USERPROFILE%\Desktop\*Reflux*" "%PUBLIC%\Desktop\*Reflux*" >> %1 2>&1
tasklist /fi "imagename eq Reflux.exe" >> %1 2>&1
