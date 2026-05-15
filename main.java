import java.util.*;

/**
 *   ÁRVORE AVL — Estrutura de Dados em Java
 *   • Sorteia 100 números de -500 a 500 e insere na árvore AVL
 *   • Verifica propriedade AVL após cada operação
 *   • Menu interativo no terminal com opção de remover 20 números
 */
class ArvoreAVL {

    
    // Nó da Árvore
    
    static class No {
        int valor;
        int altura;
        No esq, dir;

        No(int valor) {
            this.valor  = valor;
            this.altura = 1;
        }
    }
    
    // Funções Auxiliares

    static int altura(No no) {
        return (no == null) ? 0 : no.altura;
    }

    static int fatorBalanceamento(No no) {
        return (no == null) ? 0 : altura(no.esq) - altura(no.dir);
    }

    static void atualizarAltura(No no) {
        no.altura = 1 + Math.max(altura(no.esq), altura(no.dir));
    }

    // Rotações

    static No rotacaoDireita(No y) {
        No x  = y.esq;
        No T2 = x.dir;
        x.dir = y;
        y.esq = T2;
        atualizarAltura(y);
        atualizarAltura(x);
        return x;
    }

    static No rotacaoEsquerda(No x) {
        No y  = x.dir;
        No T2 = y.esq;
        y.esq = x;
        x.dir = T2;
        atualizarAltura(x);
        atualizarAltura(y);
        return y;
    }
    // Rebalanceamento (reutilizado em inserção e remoção)
    static No rebalancear(No no) {
        atualizarAltura(no);
        int fb = fatorBalanceamento(no);

        // LL
        if (fb > 1 && fatorBalanceamento(no.esq) >= 0)
            return rotacaoDireita(no);
        // LR
        if (fb > 1 && fatorBalanceamento(no.esq) < 0) {
            no.esq = rotacaoEsquerda(no.esq);
            return rotacaoDireita(no);
        }
        // RR
        if (fb < -1 && fatorBalanceamento(no.dir) <= 0)
            return rotacaoEsquerda(no);
        // RL
        if (fb < -1 && fatorBalanceamento(no.dir) > 0) {
            no.dir = rotacaoDireita(no.dir);
            return rotacaoEsquerda(no);
        }
        return no;
    }
    // Inserção

    static No inserir(No no, int valor) {
        if (no == null) return new No(valor);
        if      (valor < no.valor) no.esq = inserir(no.esq, valor);
        else if (valor > no.valor) no.dir = inserir(no.dir, valor);
        else return no;
        return rebalancear(no);
    }

    // Remoção AVL

    static No menorNo(No no) {
        while (no.esq != null) no = no.esq;
        return no;
    }

    /**
     * Remove um valor da subárvore e retorna a nova raiz balanceada.
     *
     * Casos tratados:
     *   - Nó folha    → remove diretamente
     *   - Um filho    → substitui pelo filho
     *   - Dois filhos → substitui pelo sucessor em-ordem (menor da
     *                   subárvore direita) e remove o sucessor
     */
    static No remover(No no, int valor) {
        if (no == null) {
            System.out.printf("  ⚠️  Valor %d nao encontrado na arvore.%n", valor);
            return null;
        }

        if      (valor < no.valor) no.esq = remover(no.esq, valor);
        else if (valor > no.valor) no.dir = remover(no.dir, valor);
        else {
            if (no.esq == null) return no.dir;
            if (no.dir == null) return no.esq;

            No sucessor = menorNo(no.dir);
            no.valor    = sucessor.valor;
            no.dir      = remover(no.dir, sucessor.valor);
        }

        return rebalancear(no);
    }

    // Verificação da Propriedade AVL

    static boolean ehAVLValida(No no) {
        if (no == null) return true;
        if (Math.abs(fatorBalanceamento(no)) > 1) return false;
        return ehAVLValida(no.esq) && ehAVLValida(no.dir);
    }

    
    // Percurso Em-Ordem
    

    static void emOrdem(No no, List<int[]> resultado) {
        if (no == null) return;
        emOrdem(no.esq, resultado);
        resultado.add(new int[]{no.valor, fatorBalanceamento(no)});
        emOrdem(no.dir, resultado);
    }

    // Impressão por Nível (BFS)

    static void imprimirPorNivel(No raiz) {
        if (raiz == null) { System.out.println("  Arvore vazia."); return; }

        Queue<No>      fila   = new LinkedList<>();
        Queue<Integer> niveis = new LinkedList<>();
        fila.add(raiz);
        niveis.add(0);

        int           nivelAtual = 0;
        StringBuilder linha     = new StringBuilder();

        while (!fila.isEmpty()) {
            No  no    = fila.poll();
            int nivel = niveis.poll();

            if (nivel != nivelAtual) {
                System.out.printf("  Nivel %2d: %s%n", nivelAtual, linha);
                linha      = new StringBuilder();
                nivelAtual = nivel;
            }

            int    fb    = fatorBalanceamento(no);
            String sinal = fb > 0 ? "+" : (fb == 0 ? " " : "");
            linha.append(String.format("[%5d FB:%s%d]  ", no.valor, sinal, fb));

            if (no.esq != null) { fila.add(no.esq); niveis.add(nivel + 1); }
            if (no.dir != null) { fila.add(no.dir); niveis.add(nivel + 1); }
        }
        if (linha.length() > 0)
            System.out.printf("  Nivel %2d: %s%n", nivelAtual, linha);
    }

    // Tabela Em-Ordem com FB + Resumo

    static void imprimirTabelaEmOrdem(No raiz) {
        List<int[]> resultado = new ArrayList<>();
        emOrdem(raiz, resultado);

        System.out.printf("%n  %-10s %-6s  |  %-10s %-6s  |  %-10s %-6s%n",
                "Valor", "FB", "Valor", "FB", "Valor", "FB");
        System.out.println("  " + "-".repeat(60));

        for (int i = 0; i < resultado.size(); i += 3) {
            StringBuilder row = new StringBuilder("  ");
            for (int j = i; j < Math.min(i + 3, resultado.size()); j++) {
                int    val   = resultado.get(j)[0];
                int    fb    = resultado.get(j)[1];
                String sinal = fb > 0 ? "+" : (fb == 0 ? " " : "");
                row.append(String.format("%-10s %-6s", val, sinal + fb));
                if (j < Math.min(i + 3, resultado.size()) - 1) row.append("  |  ");
            }
            System.out.println(row);
        }

        long fbZero    = resultado.stream().filter(x -> x[1] ==  0).count();
        long fbMais1   = resultado.stream().filter(x -> x[1] ==  1).count();
        long fbMenos1  = resultado.stream().filter(x -> x[1] == -1).count();
        long violacoes = resultado.stream().filter(x -> Math.abs(x[1]) > 1).count();

        System.out.printf("%n  Resumo dos Fatores de Balanceamento:%n");
        System.out.printf("     FB =  0 : %3d nos  (folhas ou subarvores simetricas)%n", fbZero);
        System.out.printf("     FB = +1 : %3d nos  (subarvore esquerda mais alta)%n",    fbMais1);
        System.out.printf("     FB = -1 : %3d nos  (subarvore direita mais alta)%n",     fbMenos1);
        if (violacoes > 0)
            System.out.printf("     |FB|> 1: %3d nos  VIOLACAO AVL!%n", violacoes);
        else
            System.out.printf("     |FB|> 1:   0 nos  Nenhuma violacao!%n");
    }

    // Verificação e Status AVL

    static void verificarEImprimirAVL(No raiz, String SEP) {
        System.out.printf("%n%s%n", SEP);
        System.out.println("  VERIFICACAO DA PROPRIEDADE AVL");
        System.out.println(SEP);
        if (ehAVLValida(raiz))
            System.out.println("\n  [OK] SIM -- A arvore E uma AVL valida!\n");
        else
            System.out.println("\n  [ERRO] NAO -- A arvore NAO e uma AVL valida!\n");
        System.out.printf("  Nos na arvore : %d%n", contarNos(raiz));
        System.out.printf("  Altura atual  : %d%n", altura(raiz));
        System.out.printf("  Raiz          : %s%n%n",
                raiz != null ? String.valueOf(raiz.valor) : "null");
    }

    /** Conta o total de nós. */
    static int contarNos(No no) {
        if (no == null) return 0;
        return 1 + contarNos(no.esq) + contarNos(no.dir);
    }
    // Remoção de 20 números com relatório linha a linha

    static No executarRemocao(No raiz, String SEP) {

        // Coleta valores atuais e embaralha
        List<int[]> nos = new ArrayList<>();
        emOrdem(raiz, nos);
        List<Integer> valores = new ArrayList<>();
        for (int[] par : nos) valores.add(par[0]);

        int qtd = Math.min(20, valores.size());
        Collections.shuffle(valores);
        List<Integer> aRemover = new ArrayList<>(valores.subList(0, qtd));

        System.out.printf("%n%s%n", SEP);
        System.out.printf("  REMOCAO DE %d NUMEROS SORTEADOS ALEATORIAMENTE%n", qtd);
        System.out.println(SEP);

        System.out.printf("%n  Valores que serao removidos:%n  ");
        for (int i = 0; i < aRemover.size(); i++) {
            System.out.printf("%6d", aRemover.get(i));
            if ((i + 1) % 10 == 0) System.out.printf("%n  ");
        }

        System.out.printf("%n%n  %-4s  %-8s  %-6s  %-6s  %-8s  %-8s%n",
                "#", "Removido", "Nos", "Altura", "Raiz", "AVL?");
        System.out.println("  " + "-".repeat(54));

        for (int i = 0; i < aRemover.size(); i++) {
            int val = aRemover.get(i);
            raiz = remover(raiz, val);

            int    nosRestantes = contarNos(raiz);
            int    altAtual     = altura(raiz);
            String raizVal      = (raiz != null) ? String.valueOf(raiz.valor) : "null";
            String avlStatus    = ehAVLValida(raiz) ? "[SIM]" : "[NAO]";

            System.out.printf("  %-4d  %-8d  %-6d  %-6d  %-8s  %-8s%n",
                    i + 1, val, nosRestantes, altAtual, raizVal, avlStatus);
        }
        System.out.println("  " + "-".repeat(54));

        return raiz;
    }

    // Menu

    static void exibirMenu(String SEP) {
        System.out.printf("%n%s%n", SEP);
        System.out.println("  MENU PRINCIPAL");
        System.out.println(SEP);
        System.out.println("  [1]  Exibir arvore em-ordem (valor + FB)");
        System.out.println("  [2]  Exibir estrutura por nivel (BFS)");
        System.out.println("  [3]  Verificar propriedade AVL");
        System.out.println("  [4]  Remover 20 numeros aleatorios");
        System.out.println("  [0]  Sair");
        System.out.printf("%s%n", SEP);
        System.out.print("  Escolha uma opcao: ");
    }
    // PROGRAMA PRINCIPAL

    public static void main(String[] args) {

        final String SEP = "=".repeat(70);
        Scanner scanner  = new Scanner(System.in);

        System.out.println(SEP);
        System.out.println("  ARVORE AVL -- Insercao de 100 Numeros Aleatorios [-500, 500]");
        System.out.println(SEP);

        // ── Geração dos números ───────────────────────────────────────
        List<Integer> pool = new ArrayList<>();
        for (int i = -500; i <= 500; i++) pool.add(i);
        Collections.shuffle(pool);
        List<Integer> numeros = new ArrayList<>(pool.subList(0, 100));

        System.out.printf("%nNumeros sorteados (%d valores):%n", numeros.size());
        for (int i = 0; i < numeros.size(); i++) {
            System.out.printf("%6d", numeros.get(i));
            if ((i + 1) % 10 == 0) System.out.println();
        }

        //Construção da Árvore AVL 
        No raiz = null;
        for (int num : numeros) raiz = inserir(raiz, num);

        System.out.printf("%nArvore AVL construida com sucesso!%n");
        System.out.printf("Raiz: %d  |  Altura: %d  |  Nos: %d%n",
                raiz.valor, altura(raiz), contarNos(raiz));

        // Verificação inicial
        verificarEImprimirAVL(raiz, SEP);

        boolean removeuAntes = false;

        // ── Loop do Menu 
        while (true) {
            exibirMenu(SEP);
            String entrada = scanner.nextLine().trim();

            switch (entrada) {

                case "1":
                    System.out.printf("%n%s%n", SEP);
                    System.out.println("  PERCURSO EM-ORDEM -- Valor + Fator de Balanceamento");
                    System.out.println(SEP);
                    imprimirTabelaEmOrdem(raiz);
                    break;

                case "2":
                    System.out.printf("%n%s%n", SEP);
                    System.out.println("  ESTRUTURA POR NIVEL (BFS)");
                    System.out.println(SEP);
                    System.out.println();
                    imprimirPorNivel(raiz);
                    break;

                case "3":
                    verificarEImprimirAVL(raiz, SEP);
                    break;

                case "4":
                    if (removeuAntes) {
                        System.out.printf("%n  A remocao ja foi executada anteriormente.%n");
                        System.out.print("  Deseja remover mais 20 numeros? (s/n): ");
                        String resp = scanner.nextLine().trim().toLowerCase();
                        if (!resp.equals("s") && !resp.equals("sim")) {
                            System.out.println("  Operacao cancelada.");
                            break;
                        }
                    }

                    int nosAntes = contarNos(raiz);
                    raiz = executarRemocao(raiz, SEP);
                    removeuAntes = true;

                    int nosDepois = contarNos(raiz);
                    System.out.printf("%n  Resumo da remocao:%n");
                    System.out.printf("     Nos antes    : %d%n", nosAntes);
                    System.out.printf("     Nos removidos: %d%n", nosAntes - nosDepois);
                    System.out.printf("     Nos restantes: %d%n", nosDepois);
                    System.out.printf("     Altura final : %d%n", altura(raiz));

                    verificarEImprimirAVL(raiz, SEP);
                    break;

                case "0":
                    System.out.printf("%n%s%n", SEP);
                    System.out.println("  Programa encerrado. Ate mais!");
                    System.out.println(SEP);
                    scanner.close();
                    return;

                default:
                    System.out.println("\n  Opcao invalida. Digite um numero de 0 a 4.");
            }
        }
    }
}