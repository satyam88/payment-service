#!/bin/bash
# One-time setup: container registry and AKS cluster.
set -e
SUFFIX=abc123            # change: lowercase letters and numbers, unique
NODE_SIZE=Standard_D2as_v6   # change if your subscription can't use it
RG=rg-payment-service
ACR=acrpayment$SUFFIX
AKS=aks-payment-service

az provider register --namespace Microsoft.ContainerRegistry --wait
az provider register --namespace Microsoft.ContainerService --wait

az group create --name $RG --location centralindia
az acr create --name $ACR --resource-group $RG --sku Basic

# --attach-acr lets the cluster pull images without a password.
az aks create --name $AKS --resource-group $RG \
  --tier free --node-count 1 --node-vm-size $NODE_SIZE \
  --attach-acr $ACR --no-ssh-key

# One namespace for each environment.
az aks get-credentials --name $AKS --resource-group $RG
kubectl create namespace dev
kubectl create namespace prod
