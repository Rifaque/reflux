@echo off
rem Runs Q:\p4\p4.ps1 with a step and its argument, so the Run box line stays short.
powershell -NoProfile -ExecutionPolicy Bypass -File Q:\p4\p4.ps1 %1 %2
