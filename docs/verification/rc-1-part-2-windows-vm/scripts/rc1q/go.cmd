@echo off
rem Runs Q:\rc1q\<step>.ps1 with its arguments, so the Run box line stays short.
powershell -NoProfile -ExecutionPolicy Bypass -File Q:\rc1q\%1.ps1 %2 %3 %4
