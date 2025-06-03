package services.plugins;

import org.antlr.v4.Tool;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;

import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Classe base abstrata que fornece funcionalidades comuns para compilação
 * e carregamento dinâmico de gramáticas ANTLR.
 */
public abstract class BaseAntlrPlugin {

    protected final String grammarFilePath;
    protected final File outputDir;
    protected final Class<?> parserClass;
    protected final Class<?> lexerClass;

    /**
     * Construtor base que inicializa a gramática ANTLR.
     *
     * @param grammarFilePath caminho para o arquivo de gramática (.g4)
     * @param tempDirPrefix   prefixo para o diretório temporário
     * @throws Exception se a geração, compilação ou carregamento falhar
     */
    protected BaseAntlrPlugin(String grammarFilePath, String tempDirPrefix) throws Exception {
        this.grammarFilePath = grammarFilePath;
        this.outputDir = Files.createTempDirectory(tempDirPrefix).toFile();

        generateParser();
        compileGeneratedSources();

        String baseName = getGrammarName(grammarFilePath);
        this.lexerClass = loadClass(baseName + "Lexer");
        this.parserClass = loadClass(baseName + "Parser");
    }

    /**
     * Executa a ferramenta ANTLR para gerar os arquivos fonte Java do lexer e parser.
     *
     * @throws Exception se o processamento ANTLR falhar
     */
    private void generateParser() throws Exception {
        Tool antlr = new Tool(new String[]{
                "-Dlanguage=Java", grammarFilePath, "-o", outputDir.getAbsolutePath()
        });
        antlr.processGrammarsOnCommandLine();
    }

    /**
     * Compila os arquivos fonte Java gerados pelo ANTLR.
     *
     * @throws IOException se a compilação falhar
     */
    private void compileGeneratedSources() throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);

        List<File> javaFiles = Files.walk(outputDir.toPath())
                .filter(f -> f.toString().endsWith(".java"))
                .map(Path::toFile)
                .toList();

        Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromFiles(javaFiles);

        // Constrói o classpath
        String currentClasspath = System.getProperty("java.class.path");
        String modulePath = System.getProperty("jdk.module.path");

        StringBuilder classpath = new StringBuilder(currentClasspath);
        if (modulePath != null && !modulePath.isEmpty()) {
            classpath.append(File.pathSeparator).append(modulePath);
        }

        // Tenta localizar o JAR do ANTLR runtime
        String[] antlrPaths = {
                findAntlrInClasspath(currentClasspath),
                findAntlrInModulePath(modulePath)
        };

        for (String path : antlrPaths) {
            if (path != null) {
                classpath.append(File.pathSeparator).append(path);
            }
        }

        List<String> options = Arrays.asList(
                "-classpath", classpath.toString(),
                "-d", outputDir.getAbsolutePath()
        );

        JavaCompiler.CompilationTask task = compiler.getTask(null, fileManager, null, options, null, compilationUnits);

        if (!task.call()) {
            throw new RuntimeException("Falha na compilação da gramática - certifique-se de que o ANTLR runtime está no classpath.");
        }

        fileManager.close();
    }

    /**
     * Tenta localizar o JAR do ANTLR runtime no classpath atual.
     *
     * @param classpath string do classpath
     * @return o caminho para o ANTLR runtime se encontrado, ou null
     */
    private String findAntlrInClasspath(String classpath) {
        if (classpath == null) return null;
        for (String path : classpath.split(File.pathSeparator)) {
            if (path.contains("antlr4-runtime") || path.contains("antlr-runtime")) {
                return path;
            }
        }
        return null;
    }

    /**
     * Tenta localizar o JAR do ANTLR runtime no module path.
     *
     * @param modulePath string do module path
     * @return o caminho para o ANTLR runtime se encontrado, ou null
     */
    private String findAntlrInModulePath(String modulePath) {
        if (modulePath == null) return null;
        for (String path : modulePath.split(File.pathSeparator)) {
            if (path.contains("antlr4-runtime") || path.contains("antlr-runtime")) {
                return path;
            }
        }
        return null;
    }

    /**
     * Carrega uma classe compilada pelo nome usando um class loader customizado.
     *
     * @param className o nome da classe a carregar
     * @return o objeto Class carregado
     * @throws Exception se o carregamento da classe falhar
     */
    private Class<?> loadClass(String className) throws Exception {
        List<URL> urls = new ArrayList<>();
        urls.add(outputDir.toURI().toURL());

        String classpath = System.getProperty("java.class.path");
        for (String path : classpath.split(File.pathSeparator)) {
            try {
                urls.add(new File(path).toURI().toURL());
            } catch (Exception e) {
                // Ignora entradas inválidas
            }
        }

        URLClassLoader loader = new URLClassLoader(urls.toArray(new URL[0]), this.getClass().getClassLoader());
        return loader.loadClass(className);
    }

    /**
     * Extrai o nome base da gramática do caminho do arquivo .g4.
     *
     * @param path o caminho completo para o arquivo de gramática
     * @return o nome da gramática (sem extensão .g4)
     */
    private String getGrammarName(String path) {
        String fileName = new File(path).getName();
        return fileName.substring(0, fileName.indexOf(".g4"));
    }

    /**
     * Cria instâncias do lexer e parser para o código fornecido.
     *
     * @param code o código fonte a analisar
     * @return array com [lexer, parser]
     * @throws Exception se a criação das instâncias falhar
     */
    protected Object[] createLexerAndParser(String code) throws Exception {
        CharStream input = CharStreams.fromString(code);
        Lexer lexer = (Lexer) lexerClass.getConstructor(CharStream.class).newInstance(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        Parser parser = (Parser) parserClass.getConstructor(TokenStream.class).newInstance(tokens);

        return new Object[]{lexer, parser};
    }


    /**
     * Retorna o nome de entrada que será usado como ponto inicial
     * para o processamento da gramática ANTLR.
     *
     * @return o nome de entrada no parser gerado
     */
    protected abstract String getEntryPointMethodName();

    /**
     * Valida a sintaxe do código fornecido usando o parser gerado.
     *
     * @param code o código fonte a validar
     * @return true se o código for sintaticamente válido; false caso contrário
     */
    public boolean validate(String code) {
        try {
            Object[] lexerParser = createLexerAndParser(code);
            Parser parser = (Parser) lexerParser[1];

            Method entryPoint = parserClass.getMethod(getEntryPointMethodName());
            entryPoint.invoke(parser);

            return parser.getNumberOfSyntaxErrors() == 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Executa análise básica do código fornecido.
     *
     * @param code o código fonte a analisar
     * @return a árvore de parse ou null se houver erro
     */
    protected ParseTree analyzeAndGetTree(String code) {
        try {
            Object[] lexerParser = createLexerAndParser(code);
            Parser parser = (Parser) lexerParser[1];

            Method entryPoint = parserClass.getMethod(getEntryPointMethodName());
            return (ParseTree) entryPoint.invoke(parser);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}