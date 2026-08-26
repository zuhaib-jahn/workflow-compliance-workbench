# Workflow file format

`.wsp` files are UTF-8 text files. Blank lines are ignored and lines beginning
with `#` are comments.

## Statements

```text
steps: StepOne, StepTwo
users: Alice, Bob
auth: StepOne=Alice,Bob
sod: StepOne,StepTwo
bod: StepOne,StepTwo
```

- `steps` declares the workflow steps.
- `users` declares the people or roles available for assignment.
- `auth` states which users may perform one step. Repeat it for each step.
- `sod` requires its two steps to be assigned to different users.
- `bod` requires its two steps to be assigned to the same user.

Identifiers are trimmed around delimiters and should be unique within their
type. A referenced step or user must have been declared.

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

Run it with:

```bash
./run.sh cli instances/invoice-approval.wsp
```

The same format can be opened from the desktop workbench.
