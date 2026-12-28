#!/bin/bash
# One-time setup: registry, App Service plan and the two web apps.
set -e
SUFFIX=abc123        # change: lowercase letters and numbers, unique
RG=rg-payment-service
ACR=acrpayment$SUFFIX

az provider register --namespace Microsoft.Web --wait
az provider register --namespace Microsoft.ContainerRegistry --wait

az group create --name $RG --location centralindia
az acr create --name $ACR --resource-group $RG --sku Basic
az appservice plan create --name plan-payment-service \
  --resource-group $RG --is-linux --sku B1

ACR_ID=$(az acr show --name $ACR --query id --output tsv)

for ENV in dev prod; do
  APP=payment-service-$ENV-$SUFFIX
  # A sample image for now. The pipeline replaces it.
  az webapp create --name $APP --resource-group $RG \
    --plan plan-payment-service --https-only true \
    --container-image-name mcr.microsoft.com/appsvc/staticsite:latest

  # Let the web app pull from ACR with its own identity, no password.
  az webapp identity assign --name $APP --resource-group $RG \
    --role AcrPull --scope $ACR_ID
  az webapp config set --name $APP --resource-group $RG \
    --acr-use-identity true --acr-identity '[system]'
  az webapp config appsettings set --name $APP --resource-group $RG \
    --settings WEBSITES_PORT=8081
done
