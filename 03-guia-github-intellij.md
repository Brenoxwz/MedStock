# Guia Prático: IntelliJ IDEA + JDK 17 + GitHub

Este guia segue exatamente a **Etapa 1** e a **Etapa 4** do roteiro da disciplina **Engenharia de Software II (UNIFAN)**.

---

## 1. Instalar o Java JDK 17+ e o IntelliJ IDEA

1. Baixe e instale o **Eclipse Temurin JDK 17 (LTS)** ou **JDK 21 (LTS)** em: https://adoptium.net/
   - Durante a instalação no Windows, marque a opção **"Set JAVA_HOME variable"** e **"Add to PATH"**.
2. Baixe o **IntelliJ IDEA Community Edition** (gratuito) em: https://www.jetbrains.com/idea/download/
3. Abra o IntelliJ IDEA -> **Open** -> selecione a pasta `medstock-unifan` -> clique em **Trust Project**.
4. Aguarde o IntelliJ carregar o `pom.xml`. Em seguida:
   - Para rodar o sistema: abra `src/main/java/br/edu/unifan/medstock/Main.java` e clique no ícone verde **Run ▶**.
   - Para rodar os testes unitários: abra `src/test/java/br/edu/unifan/medstock/EstoqueServiceTest.java` e clique em **Run ▶**.

---

## 2. Subir o Projeto para o GitHub

1. Crie um novo repositório vazio no seu GitHub (ex: `medstock-unifan`, sem marcar README/gitignore pois o projeto já possui ambos).
2. No terminal (dentro da pasta `medstock-unifan`), conecte o repositório remoto e faça o push:

```bash
git branch -M main
git remote add origin https://github.com/SEU_USUARIO/medstock-unifan.git
git push -u origin main

# Tag da entrega final (Rubrica de Avaliação)
git tag -a v1.0 -m "Entrega final MedStock UNIFAN v1.0 - Engenharia de Software II"
git push origin v1.0
```

3. Comandos Maven úteis para validação da entrega:
   - `mvn test` — executa toda a suíte JUnit 5 (unitários + integração) e gera cobertura JaCoCo.
   - `mvn verify` — garante cobertura mínima `> 80%` (JaCoCo) e empacota o JAR.
   - `mvn javadoc:javadoc` — gera a documentação JavaDoc em `target/site/apidocs/`.

4. Dica para entregas da disciplina (commits frequentes):
   Sempre que concluir uma tarefa do **Taiga**, faça commits descritivos seguindo o padrão convencional:
   - `feat: adiciona filtro de medicamentos controlados`
   - `fix: corrige validacao de quantidade negativa na entrada`
   - `docs: atualiza planejamento da sprint 2`
   - `test: adiciona caso de teste para vencimento proximo`
