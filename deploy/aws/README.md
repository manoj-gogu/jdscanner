# Deploy JDScanner to AWS EC2

One EC2 instance runs the Docker Compose stack.

- The IAM role allows Session Manager access and reading one Parameter Store secret
- The security group opens only port 8080, only to the address range you choose
- No SSH port or key pair; use Session Manager
- IMDSv2 is required and the disk is encrypted
- Traffic is plain HTTP, so keep `AllowedCidr` narrow and send no real personal data

EC2, disk and public IPv4 usage can be billed. Delete the stack when finished.

## Steps

Needs the AWS CLI, configured with your account. Run from the repo root.

```bash
export AWS_REGION=us-east-1

# 1. Store the database password
aws ssm put-parameter --region $AWS_REGION --name /jdscanner/db-password \
  --type SecureString --value "$(openssl rand -hex 24)"

# 2. Pick the default VPC, one of its public subnets, and your IP
VPC=$(aws ec2 describe-vpcs --region $AWS_REGION --filters Name=is-default,Values=true \
  --query 'Vpcs[0].VpcId' --output text)
SUBNET=$(aws ec2 describe-subnets --region $AWS_REGION --filters Name=vpc-id,Values=$VPC \
  Name=default-for-az,Values=true --query 'Subnets[0].SubnetId' --output text)
MYIP=$(curl -s https://checkip.amazonaws.com)/32

# 3. Create the stack (add RepoRef=<branch> before this folder is merged to main)
aws cloudformation deploy --region $AWS_REGION --stack-name jdscanner \
  --template-file deploy/aws/cloudformation.yml --capabilities CAPABILITY_IAM \
  --parameter-overrides VpcId=$VPC SubnetId=$SUBNET AllowedCidr=$MYIP

# 4. Get the health URL. The first build takes several minutes.
aws cloudformation describe-stacks --region $AWS_REGION --stack-name jdscanner \
  --query 'Stacks[0].Outputs' --output table
```

If it does not come up, connect with `aws ssm start-session --target <InstanceId>`
and read `/var/log/cloud-init-output.log`.

## Tear down

```bash
aws cloudformation delete-stack --region $AWS_REGION --stack-name jdscanner
aws ssm delete-parameter --region $AWS_REGION --name /jdscanner/db-password
```
