# CatDog API (`cat_dog`) - Workspace Multi-Versão

Este pacote contém o código-fonte completo da API `cat_dog` pronto para compilar nas 4 plataformas solicitadas:
- `1.20.1-forge` (Java 17)
- `1.20.1-fabric` (Java 17)
- `1.21.1-neoforge` (Java 21)
- `1.21.1-fabric` (Java 21)

## Como gerar os arquivos `.jar`
1. Abra o terminal na pasta onde você extraiu este ZIP.
2. Execute o comando Gradle para compilar todas as versões de uma vez (requer Gradle instalado ou o wrapper `gradlew` da sua IDE como IntelliJ IDEA):
   ```bash
   gradle build
   ```
3. Os 4 arquivos `.jar` prontos serão gerados dentro de cada subpasta em `build/libs/`:
   - `1.20.1-forge/build/libs/1.20.1-forge-1.0.0-1.20.1-forge.jar`
   - `1.20.1-fabric/build/libs/1.20.1-fabric-1.0.0-1.20.1-fabric.jar`
   - `1.21.1-neoforge/build/libs/1.21.1-neoforge-1.0.0-1.21.1-neoforge.jar`
   - `1.21.1-fabric/build/libs/1.21.1-fabric-1.0.0-1.21.1-fabric.jar`
