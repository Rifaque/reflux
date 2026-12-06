@echo off
call Q:\common.cmd
set R=%L%\a.txt
echo === A: fresh silent install of the RC 1 installer > %R%
ver >> %R%
whoami >> %R%
certutil -hashfile Q:\reflux-0.9.0-beta.3-windows-x64-setup.exe SHA256 >> %R%
call Q:\state.cmd %R%
start "" /wait Q:\reflux-0.9.0-beta.3-windows-x64-setup.exe /VERYSILENT /SUPPRESSMSGBOXES /NORESTART /LOG=%L%\a-install.log
echo install exit %ERRORLEVEL% >> %R%
call Q:\state.cmd %R%
echo === first launch >> %R%
start "" "%APP%\Reflux.exe"
timeout /t 40 /nobreak > nul
call Q:\state.cmd %R%
copy /y "%DATA%\reflux.log" %L%\a-reflux.log > nul
echo === B: the installer while Reflux runs >> %R%
start "" /wait Q:\reflux-0.9.0-beta.3-windows-x64-setup.exe /VERYSILENT /SUPPRESSMSGBOXES /NORESTART /LOG=%L%\b-running.log
echo install-while-running exit %ERRORLEVEL% >> %R%
echo === A done >> %R%
