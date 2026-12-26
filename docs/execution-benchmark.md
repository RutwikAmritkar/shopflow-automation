# Sequential vs. Parallel Execution Benchmark

## Scope & Conditions
- **Suite**: 27 offline unit tests + 7 `@ui and @smoke` Cucumber scenarios (`34` total Surefire tests)
- **Browser**: Local Chrome `159.0.8154.113` (headless `1440x900`)
- **Commands**:
  - Sequential (`1` worker): `.\mvnw.cmd test -Pui -Pci -Dbrowser=chrome "-Dparallel.threads=1" "-Dcucumber.filter.tags=@ui and @smoke"`
  - Parallel (`2` workers): `.\mvnw.cmd test -Pui -Pci -Dbrowser=chrome "-Dparallel.threads=2" "-Dcucumber.filter.tags=@ui and @smoke"`

## Measured Results

| Metric | Sequential (1 Worker) | Parallel (2 Workers) |
|---|---|---|
| **Tests Executed** | 34 | 34 |
| **Passed / Failed / Skipped** | 34 / 0 / 0 | 34 / 0 / 0 |
| **Surefire Elapsed Time** | **87.57 s** | **61.29 s** |
| **Maven Total Time** | 94 s (`01:34 min`) | 67 s (`01:07 min`) |

## Calculations
- **Speedup**: $87.57 / 61.29 = 1.43\times$
- **Time Reduction**: $((87.57 - 61.29) / 87.57) \times 100 = 30.01\%$
- **Parallel Efficiency (2 workers)**: $(1.43 / 2) \times 100 = 71.44\%$
