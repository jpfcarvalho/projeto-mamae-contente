# Task 2 Report: Backend — Add listarVendasBazar/Avulsas to VendaService

## Status: DONE

## Changes Made
- **VendaService.java**: Added `List<VendaDTO> listarVendasBazar()` and `List<VendaDTO> listarVendasAvulsas()` method declarations
- **VendaServiceImpl.java**: Implemented both methods using `vendaRepository.findByEventoIdIsNotNull()` / `findByEventoIdIsNull()` with `vendaMapper::toDTO` and `@Transactional(readOnly = true)`

## Commit
- `048325f` — Add listarVendasBazar and listarVendasAvulsas to VendaService

## Build Verification
- `mvn compile -q` passed with no errors

## Concerns
None.
