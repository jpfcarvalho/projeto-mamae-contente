# Task 1 Report: Backend — Add eventoId/eventoNome to VendaDTO and VendaMapper

**Status:** DONE

## Changes made

1. **VendaDTO.java** — Added `Long eventoId` and `String eventoNome` fields to the record, between `statusPagamento` and `itens`.

2. **VendaMapper.java** — Added null-safe extraction of `eventoId` and `eventoNome` from `entity.getEvento()` before constructing the `VendaDTO`, and passed them as arguments to the record constructor.

## Verification

- `mvn compile -q` completed with no errors.
- Git commit created: `e5eec60 feat: add eventoId/eventoNome to VendaDTO and VendaMapper`

## Commit

```
e5eec60 feat: add eventoId/eventoNome to VendaDTO and VendaMapper
```
