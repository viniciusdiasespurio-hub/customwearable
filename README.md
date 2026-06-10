# Custom Wearable Mod — Forge 1.21.1

## O que esse mod faz
- Coloca **qualquer item** em qualquer slot de armadura (cabeça, peitoral, calças, botas)
- Até **3 itens por slot**
- Ajusta o **tamanho visual** de cada item (escala 0.1x até 3.0x)
- Interface gráfica acessada com a tecla **V**

---

## Como compilar o mod

### Pré-requisitos
- **JDK 21** — https://adoptium.net/
- **IntelliJ IDEA** (recomendado) ou Eclipse

### Passo a passo

1. Baixe o **Forge MDK 1.21.1** em: https://files.minecraftforge.net/
   - Clique em "Mdk" (não o installer)

2. Extraia o MDK numa pasta, depois **copie todos os arquivos deste projeto** por cima

3. Abra o terminal na pasta do projeto e rode:
   ```
   ./gradlew genIntellijRuns   (Linux/Mac)
   gradlew.bat genIntellijRuns (Windows)
   ```

4. Abra o projeto no IntelliJ (File > Open > selecione a pasta)

5. Para compilar o `.jar` final:
   ```
   ./gradlew build
   ```
   O arquivo ficará em: `build/libs/customwearable-1.0.0.jar`

---

## Como instalar o mod no Minecraft

### 1. Instale o Forge
1. Acesse https://files.minecraftforge.net/
2. Selecione a versão **1.21.1**
3. Clique em **Installer** e baixe
4. Execute o arquivo `.jar` baixado (precisa do Java instalado)
5. Escolha **"Install client"** e clique OK
6. Abra o Launcher do Minecraft — aparecerá um novo perfil **"forge-1.21.1"**

### 2. Instale o mod
1. Abra o Minecraft Launcher
2. Clique em **Instalações** (aba no topo)
3. Passe o mouse em **forge-1.21.1** e clique na **pasta** 📁
4. Dentro dessa pasta, abra a pasta **mods** (crie se não existir)
5. Copie o arquivo `customwearable-1.0.0.jar` para dentro da pasta **mods**

### 3. Jogue!
1. Selecione o perfil **forge-1.21.1** no launcher
2. Clique em **Jogar**
3. No jogo, pressione **V** para abrir o menu Custom Wearable

---

## Como usar o menu (tecla V)

| Ação | Como fazer |
|------|-----------|
| Selecionar slot | Clique nos botões à esquerda (Cabeça, Peitoral, Calças, Botas) |
| Adicionar item | Segure o item na mão principal, ajuste a escala e clique **"+ Adicionar item da mão"** |
| Remover item | Clique em **"Remover #1"**, **"#2"** ou **"#3"** |
| Mudar tamanho | Digite um valor entre **0.1** e **3.0** no campo Escala e clique **"Aplicar escala"** |

### Exemplos de escala
- `0.3` → item bem pequeno (ex: élitro minúsculo na cabeça)
- `1.0` → tamanho normal
- `2.0` → item grande
- `3.0` → item gigante

---

## Estrutura do projeto

```
src/main/java/com/customwearable/
├── CustomWearable.java          ← Classe principal
├── capability/
│   └── WearableCapability.java  ← Salva dados do jogador
├── network/
│   ├── WearableNetwork.java     ← Registro de rede
│   ├── WearablePacket.java      ← Cliente → Servidor
│   └── SyncWearablePacket.java  ← Servidor → Cliente
├── gui/
│   └── WearableScreen.java      ← Interface gráfica (tecla V)
├── renderer/
│   └── WearableRenderLayer.java ← Renderização visual
└── event/
    ├── WearableEvents.java       ← Eventos do servidor
    └── WearableClientEvents.java ← Eventos do cliente
```
