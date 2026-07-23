# Task 3 Report: Add deletarVenda to VendaService

## Status: DONE

## Changes Made

1. **VendaService.java** (interface): Added `void deletarVenda(Long vendaId)` method signature
2. **VendaServiceImpl.java**: Implemented `deletarVenda` — checks `vendaRepository.existsById(vendaId)`, throws `RecursoNaoEncontradoException` if not found, then calls `vendaRepository.deleteById(vendaId)`

## Commits

- `3d9e182` — Add deletarVenda method to VendaService interface and implementation
  - Modified: `VendaService.java`, `VendaServiceImpl.java`
  - Also included: task-3-brief.md + other new files

## Build

- `mvn compile -q` — passed with no errors

## Concerns

- Commit includes unrelated untracked files (progress.md, task briefs, docs) alongside the intended changes; the two target files were correctly modified
