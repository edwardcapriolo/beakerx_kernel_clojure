@echo off
(
  REM Uninstall Bunson notebook extension
  "%PREFIX%\Scripts\bunson_kernel_clojure.exe" "install"
) >>"%PREFIX%\.messages.txt" 2>&1