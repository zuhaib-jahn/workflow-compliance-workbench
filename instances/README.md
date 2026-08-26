# Workflow Instances

## Purpose
This directory contains reusable `.wsp` workflow instance files.

These files let the same workflow be:
- run through the CLI
- imported into the GUI
- reused in tests and demonstrations
- shared as a small, readable test case

The `.wsp` files make behaviour easier to reproduce and explain.

## Included Files
- `invoice-approval.wsp`
- `payment-release-bod.wsp`
- `single-approver-bottleneck.wsp`

## What A `.wsp` File Represents
A `.wsp` file is a small text description of a workflow.

It tells the program:
- which steps exist
- which users exist
- which users are authorised for each step
- which SoD rules exist
- which BoD rules exist

## File Format
Each file uses a simple line-based format.

Supported lines:
- `steps: step1, step2, ...`
- `users: user1, user2, ...`
- `auth: Step=User1,User2`
- `sod: Step1,Step2`
- `bod: Step1,Step2`

Blank lines are ignored.
Lines beginning with `#` are treated as comments.

## Example
```text
# Invoice approval with separation of duty
steps: EnterInvoice, ApprovePayment, ReleaseFunds
users: Alice, Bob
auth: EnterInvoice=Alice,Bob
auth: ApprovePayment=Bob
auth: ReleaseFunds=Alice,Bob
sod: EnterInvoice,ApprovePayment
```

## What The Example Means
- the workflow has three steps
- there are two users: Alice and Bob
- both Alice and Bob may enter the invoice
- only Bob may approve the payment
- both Alice and Bob may release funds
- the user who enters the invoice must not also approve the payment

## Where The Format Is Used
The same `.wsp` format is accepted by:
- the CLI
- the GUI import route
- the instance loader tests
- demonstrations and regression examples

## How To Run One Of These Files
From the repository root:
- macOS or Linux: `./run.sh cli instances/payment-release-bod.wsp`
- Windows Command Prompt: `run.cmd cli instances\payment-release-bod.wsp`
- Windows PowerShell: `.\run.cmd cli instances\payment-release-bod.wsp`

From the repository root after building:
```bash
java -jar target/workflow-compliance-workbench-jar-with-dependencies.jar instances/payment-release-bod.wsp
```
