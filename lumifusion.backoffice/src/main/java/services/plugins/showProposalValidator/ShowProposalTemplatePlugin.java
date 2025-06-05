package services.plugins.showProposalValidator;

import java.util.List;

/**
 * Interface para validação e análise de templates de propostas de show.
 * Fornece funcionalidades para validar sintaxe e extrair informações estruturais
 * de templates escritos na linguagem de propostas.
 */
public interface ShowProposalTemplatePlugin {

    /**
     * Valida a sintaxe do template de proposta fornecido.
     *
     * @param proposalTemplate o código do template de proposta a ser validado
     * @return true se o template for sintaticamente válido; false caso contrário
     */
    boolean validate(String proposalTemplate);

    /**
     * Executa análise detalhada do template de proposta e exibe informações estruturais.
     *
     * @param proposalTemplate o código do template de proposta a ser analisado
     */
    void analyze(String proposalTemplate);

    /**
     * Extrai todas as seções definidas no template de proposta.
     *
     * @param proposalTemplate o código do template de proposta
     * @return lista de nomes das seções encontradas no template
     */
    List<String> getAllSections(String proposalTemplate);

    /**
     * Extrai todas as variáveis/placeholders definidos no template.
     *
     * @param proposalTemplate o código do template de proposta
     * @return lista de nomes das variáveis encontradas no template
     */
    List<String> getAllVariables(String proposalTemplate);

    /**
     * Valida se o template contém todas as seções obrigatórias.
     *
     * @param proposalTemplate o código do template de proposta
     * @param requiredSections lista de seções que devem estar presentes
     * @return true se todas as seções obrigatórias estiverem presentes; false caso contrário
     */
    boolean validateRequiredSections(String proposalTemplate, List<String> requiredSections);


}
