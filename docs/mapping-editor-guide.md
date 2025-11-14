# Mapping Editor Guide

## Overview

The Mapping Editor allows business users to create versioned, low-code bank mappings that transform canonical payment data into bank-specific formats.

## Creating a Mapping

1. Navigate to **Admin > Mappings** in the UI
2. Enter a **Bank ID** (e.g., "bank-a", "chase-bank")
3. Define the mapping in JSON format:

```json
{
  "fieldMappings": [
    {
      "from": "CstmrCdtTrfInitn.GrpHdr.MsgId",
      "to": "PaymentFile.Header.MessageId"
    },
    {
      "from": "CstmrCdtTrfInitn.PmtInf.CdtTrfTxInf[].Amt.InstdAmt",
      "to": "PaymentFile.Transactions[].Amount"
    }
  ],
  "transformations": [
    {
      "field": "PaymentFile.Header.MessageId",
      "type": "prefix",
      "value": "BANK-A-"
    }
  ]
}
```

## Mapping Structure

### Field Mappings
- `from`: Path in canonical format (dot notation, array indices)
- `to`: Path in bank-specific format

### Transformations
- `type`: Transformation type (prefix, suffix, format, etc.)
- `value`: Transformation value

## Versioning

- Each mapping version is immutable
- New versions are created automatically
- Previous versions remain accessible for rollback

## Simulation

Use the **Simulation** tab to preview transformations before deploying:
1. Select a file ID and bank ID
2. Click "Simulate Transformation"
3. Review the generated bank-specific format

## Best Practices

1. Test mappings in simulation mode first
2. Use descriptive bank IDs
3. Document complex transformations
4. Keep mapping definitions versioned in source control

