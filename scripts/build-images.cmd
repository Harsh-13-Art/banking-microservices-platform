@echo off
setlocal
if "%IMAGE_TAG%"=="" set IMAGE_TAG=local
call mvnw.cmd -B -DskipTests -pl libraries/common -am install
if errorlevel 1 exit /b 1
for %%M in (platform/configserver platform/eurekaserver services/accounts services/cards services/loans platform/gatewayserver platform/message) do (
  call mvnw.cmd -B -DskipTests -Dimage.tag=%IMAGE_TAG% -pl %%M package jib:dockerBuild
  if errorlevel 1 exit /b 1
)
echo Built HarshBank images with tag %IMAGE_TAG%
endlocal
