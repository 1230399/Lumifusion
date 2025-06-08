package services.plugins;

import org.antlr.v4.Tool;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;

import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.*;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public abstract class BaseG4Plugin {

    protected final String grammarName;
    protected final String grammarCode;
    protected final File outputDir;
    protected final Class<?> parserClass;
    protected final Class<?> lexerClass;
    private final PrintWriter logWriter;

    protected BaseG4Plugin(String grammarName, String grammarCode, String tempDirPrefix) throws Exception {
        this.grammarName = grammarName;
        this.grammarCode = grammarCode;
        this.outputDir = Files.createTempDirectory(tempDirPrefix).toFile();

        // Criar arquivo de log
        File logFile = new File(outputDir, "grammar_processing.log");
        this.logWriter = new PrintWriter(new FileWriter(logFile));

        log("=== PROCESSAMENTO DA GRAMÁTICA ===");
        log("Gramática: " + grammarName);
        log("Diretório de saída: " + outputDir.getAbsolutePath());
        log("Timestamp: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        log("");

        try {
            verifyAntlrDependencies();
            File grammarFile = createTempGrammarFile();
            generateParser(grammarFile);
            compileGeneratedSources();

            this.lexerClass = loadClass(grammarName + "Lexer");
            this.parserClass = loadClass(grammarName + "Parser");

            log("✓ Gramática processada com sucesso!");
        } finally {
            if (logWriter != null) {
                logWriter.close();
            }
        }
    }

    private void log(String message) {
        if (logWriter != null) {
            logWriter.println(message);
            logWriter.flush();
        }
    }

    private void verifyAntlrDependencies() {
        try {
            Class.forName("org.antlr.v4.runtime.ParserRuleContext");
            Class.forName("org.antlr.v4.runtime.tree.ParseTreeListener");
            Class.forName("org.antlr.v4.runtime.Parser");
            log("✓ Dependências do ANTLR encontradas");
        } catch (ClassNotFoundException e) {
            log("ERRO: Dependências do ANTLR não encontradas no classpath");
            throw new RuntimeException("ERRO: Dependências do ANTLR não encontradas no classpath. " +
                    "Certifique-se de que antlr4-runtime está incluído como dependência.", e);
        }
    }

    private File createTempGrammarFile() throws IOException {
        File grammarFile = new File(outputDir, grammarName + ".g4");
        Files.write(grammarFile.toPath(), grammarCode.getBytes());
        log("Arquivo de gramática criado: " + grammarFile.getAbsolutePath());
        return grammarFile;
    }

    private void generateParser(File grammarFile) throws Exception {
        log("Gerando parser a partir da gramática...");

        Tool antlr = new Tool(new String[]{
                "-Dlanguage=Java",
                grammarFile.getAbsolutePath(),
                "-o", outputDir.getAbsolutePath(),
                "-visitor",
                "-listener"
        });

        antlr.processGrammarsOnCommandLine();
        listGeneratedFiles();
    }

    private void compileGeneratedSources() throws IOException {
        log("Compilando fontes geradas...");

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            log("ERRO: Compilador Java não encontrado");
            throw new RuntimeException("Compilador Java não encontrado. Certifique-se de estar usando JDK, não JRE.");
        }

        StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);

        List<File> javaFiles = Files.walk(outputDir.toPath())
                .filter(f -> f.toString().endsWith(".java"))
                .map(Path::toFile)
                .collect(Collectors.toList());

        if (javaFiles.isEmpty()) {
            log("ERRO: Nenhum arquivo Java foi gerado pelo ANTLR");
            throw new RuntimeException("Nenhum arquivo Java foi gerado pelo ANTLR");
        }

        log("Arquivos Java para compilação: " + javaFiles.size());
        javaFiles.forEach(f -> log("  " + f.getName()));

        Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromFiles(javaFiles);

        String fullClasspath = buildRobustClasspath();

        List<String> options = Arrays.asList(
                "-classpath", fullClasspath,
                "-d", outputDir.getAbsolutePath(),
                "-Xlint:none"
        );

        log("Iniciando compilação...");
        JavaCompiler.CompilationTask task = compiler.getTask(null, fileManager, null, options, null, compilationUnits);

        boolean success = task.call();
        fileManager.close();

        if (!success) {
            log("ERRO: Falha na compilação!");
            log("Classpath usado: " + fullClasspath);
            listGeneratedFiles();
            throw new RuntimeException("Falha na compilação da gramática gerada");
        }

        log("✓ Compilação bem-sucedida");
    }

    private String buildRobustClasspath() {
        List<String> classpathEntries = new ArrayList<>();

        String currentClasspath = System.getProperty("java.class.path");
        classpathEntries.addAll(Arrays.asList(currentClasspath.split(File.pathSeparator)));

        findAntlrJars(classpathEntries);

        List<String> validEntries = classpathEntries.stream()
                .distinct()
                .filter(path -> new File(path).exists())
                .collect(Collectors.toList());

        String result = String.join(File.pathSeparator, validEntries);
        log("Classpath construído com " + validEntries.size() + " entradas");

        return result;
    }

    private void findAntlrJars(List<String> classpathEntries) {
        String classpath = System.getProperty("java.class.path");
        Arrays.stream(classpath.split(File.pathSeparator))
                .filter(path -> path.contains("antlr") && path.endsWith(".jar"))
                .forEach(path -> {
                    log("Encontrou JAR ANTLR: " + path);
                    classpathEntries.add(path);
                });

        String userHome = System.getProperty("user.home");
        File m2Repo = new File(userHome, ".m2/repository/org/antlr");
        if (m2Repo.exists()) {
            try {
                Files.walk(m2Repo.toPath())
                        .filter(p -> p.toString().endsWith(".jar"))
                        .filter(p -> p.toString().contains("antlr4-runtime") ||
                                   (p.toString().contains("antlr4") && !p.toString().contains("maven-plugin")))
                        .forEach(p -> {
                            log("Encontrou JAR ANTLR no repositório Maven: " + p);
                            classpathEntries.add(p.toString());
                        });
            } catch (IOException e) {
                log("Erro ao procurar JARs do ANTLR no repositório Maven: " + e.getMessage());
            }
        }
    }

    private Class<?> loadClass(String className) throws Exception {
        List<URL> urls = new ArrayList<>();
        urls.add(outputDir.toURI().toURL());

        String classpath = System.getProperty("java.class.path");
        for (String path : classpath.split(File.pathSeparator)) {
            try {
                File file = new File(path);
                if (file.exists()) {
                    urls.add(file.toURI().toURL());
                }
            } catch (Exception e) {
                // Ignora entradas inválidas silenciosamente
            }
        }

        log("Carregando classe: " + className);
        URLClassLoader loader = new URLClassLoader(urls.toArray(new URL[0]), this.getClass().getClassLoader());

        try {
            Class<?> clazz = loader.loadClass(className);
            log("✓ Classe carregada com sucesso: " + className);
            return clazz;
        } catch (ClassNotFoundException e) {
            log("ERRO: Não foi possível carregar a classe: " + className);
            log("Verifique se a compilação foi bem-sucedida");
            throw e;
        }
    }

    protected Object[] createLexerAndParser(String code) throws Exception {
        CharStream input = CharStreams.fromString(code);
        Lexer lexer = (Lexer) lexerClass.getConstructor(CharStream.class).newInstance(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        Parser parser = (Parser) parserClass.getConstructor(TokenStream.class).newInstance(tokens);
        return new Object[]{lexer, parser};
    }

    protected ParseTree analyzeAndGetTree(String code) {
        try {
            Object[] lexerParser = createLexerAndParser(code);
            Parser parser = (Parser) lexerParser[1];
            Method entryPoint = parserClass.getMethod(getEntryPointMethodName());
            return (ParseTree) entryPoint.invoke(parser);
        } catch (Exception e) {
            // Log do erro seria aqui se necessário
            return null;
        }
    }

    protected abstract String getEntryPointMethodName();

    protected void listGeneratedFiles() {
        log("Arquivos no diretório de saída:");
        try {
            Files.walk(outputDir.toPath())
                    .forEach(path -> log("  " + path.toFile().getName()));
        } catch (IOException e) {
            log("Erro ao listar arquivos: " + e.getMessage());
        }
    }

}