#!/bin/bash

# BTG Pactual - Fondos de Inversión
# AWS CloudFormation Deployment Script

set -e

# Configuration
STACK_NAME="btg-fondos-api"
ENVIRONMENT="production"
REGION="us-east-1"
TEMPLATE_FILE="template.yaml"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}BTG Pactual - Fondos de Inversión${NC}"
echo -e "${GREEN}AWS CloudFormation Deployment${NC}"
echo -e "${GREEN}========================================${NC}"

# Check if AWS CLI is installed
if ! command -v aws &> /dev/null; then
    echo -e "${RED}Error: AWS CLI is not installed${NC}"
    exit 1
fi

# Check if user is authenticated
if ! aws sts get-caller-identity &> /dev/null; then
    echo -e "${RED}Error: AWS credentials not configured${NC}"
    exit 1
fi

# Prompt for JWT Secret
echo -e "${YELLOW}Enter JWT Secret (min 32 characters):${NC}"
read -s JWT_SECRET

if [ ${#JWT_SECRET} -lt 32 ]; then
    echo -e "${RED}Error: JWT Secret must be at least 32 characters${NC}"
    exit 1
fi

echo -e "\n${GREEN}Deploying CloudFormation stack...${NC}"

# Deploy CloudFormation stack
aws cloudformation deploy \
    --template-file $TEMPLATE_FILE \
    --stack-name $STACK_NAME \
    --parameter-overrides \
        EnvironmentName=$ENVIRONMENT \
        JWTSecret=$JWT_SECRET \
    --capabilities CAPABILITY_IAM \
    --region $REGION

if [ $? -eq 0 ]; then
    echo -e "${GREEN}Stack deployed successfully!${NC}"
    
    # Get outputs
    echo -e "\n${GREEN}Stack Outputs:${NC}"
    aws cloudformation describe-stacks \
        --stack-name $STACK_NAME \
        --region $REGION \
        --query 'Stacks[0].Outputs' \
        --output table
    
    # Get ECR repository URI
    ECR_URI=$(aws cloudformation describe-stacks \
        --stack-name $STACK_NAME \
        --region $REGION \
        --query 'Stacks[0].Outputs[?OutputKey==`ECRRepositoryURI`].OutputValue' \
        --output text)
    
    echo -e "\n${YELLOW}Next steps:${NC}"
    echo -e "1. Build Docker image: ${GREEN}docker build -t btg-fondos-api .${NC}"
    echo -e "2. Tag image: ${GREEN}docker tag btg-fondos-api:latest $ECR_URI:latest${NC}"
    echo -e "3. Login to ECR: ${GREEN}aws ecr get-login-password --region $REGION | docker login --username AWS --password-stdin $ECR_URI${NC}"
    echo -e "4. Push image: ${GREEN}docker push $ECR_URI:latest${NC}"
    echo -e "5. Update ECS service to deploy new version"
else
    echo -e "${RED}Stack deployment failed${NC}"
    exit 1
fi
