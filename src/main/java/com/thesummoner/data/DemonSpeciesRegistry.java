package com.thesummoner.data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DemonSpeciesRegistry {

    public record DemonAttack(
            String name,
            int unlockLevel,
            String typeLabel,
            String description
    ) {}

    public record DemonEntry(
            String id,
            int number,
            String name,
            int demonClass,
            String element,
            String habitat,
            String description,
            List<DemonAttack> attacks,
            Map<Character, Integer> palette,
            String[] spriteRows
    ) {}

    private static final Map<String, DemonEntry> ENTRIES = new LinkedHashMap<>();

    static {
        register(new DemonEntry(
                "the_summoner:mite",
                1,
                "Ácaro Etéreo (Mite)",
                1,
                "Éter Puro",
                "Fendas Etéreas Rasas",
                "Pequeno demônio esférico e translúcido, comumente usado por iniciantes para treinar canalização básica de Mana.",
                List.of(
                        new DemonAttack("Pulso Etéreo", 1, "Ativo • Éter", "Dispara uma pequena centelha de energia pura."),
                        new DemonAttack("Sifão de Mana", 2, "Passivo • Suporte", "Aumenta levemente a regeneração de Mana enquanto infuso."),
                        new DemonAttack("Estouro Estático", 4, "Ativo • Área", "Libera uma onda de choque que empurra inimigos próximos.")
                ),
                Map.of(
                        'B', 0xFF38BDF8,
                        'C', 0xFFBAE6FD,
                        'D', 0xFF0284C7,
                        'E', 0xFFFFFFFF
                ),
                new String[]{
                        "................",
                        "......BBBB......",
                        "....BBCCCCBB....",
                        "...BCCCCCCCCB...",
                        "..BCDEEBBEDCCB..",
                        "..BCDEEBBEDCCB..",
                        "..BCCCCCCCCCCB..",
                        "...BDCCCCCCDB...",
                        "....BBDDDDDB....",
                        "...B..BBBB..B...",
                        "..B..........B..",
                        "................",
                        "................",
                        "................",
                        "................",
                        "................"
                }
        ));

        register(new DemonEntry(
                "the_summoner:salamander",
                2,
                "Salamandra",
                2,
                "Fogo",
                "Savanas, Terras Áridas e Basalto",
                "Demônio ágil de pele cor de vinho bordô e olhos âmbar brilhantes. Fiel companheiro de batalha capaz de cuspir rajadas de fogo.",
                List.of(
                        new DemonAttack("Garras Ígneas", 1, "Corpo-a-Corpo • 5 Dano", "Investida rápida com garras aquecidas contra alvos próximos."),
                        new DemonAttack("Sopro de Salamandra", 1, "Distância • Fogo", "Cospe plumas de fogo ardente em inimigos a média distância."),
                        new DemonAttack("Chuva de Brasas", 3, "Evolução • Área", "Dispara múltiplas fagulhas incendiárias em leque."),
                        new DemonAttack("Escama de Magma", 5, "Evolução • Defesa", "Endurece a pele bordô, reduzindo dano físico recebido.")
                ),
                Map.of(
                        'R', 0xFF7F1D2E,
                        'L', 0xFFA62639,
                        'Y', 0xFFFFBF00,
                        'O', 0xFFF97316,
                        'B', 0xFF451A1A
                ),
                new String[]{
                        "................",
                        ".....RRRRRR.....",
                        "....RLLLLLLR....",
                        "....RLYYLYYR....",
                        "....RLLLLLLR....",
                        ".....RRBBBR.....",
                        "....RLLLLLLR....",
                        "...RRLLLLLLRR...",
                        "..R..RLLLLR..R..",
                        ".....RLLLLR.....",
                        "....RRLLLLRR....",
                        ".....RLLLLR.....",
                        "......RLLR......",
                        ".......RRO......",
                        "........OO......",
                        "................"
                }
        ));

        register(new DemonEntry(
                "the_summoner:vulpid",
                3,
                "Vulpid",
                2,
                "Éter & Ilusão",
                "Florestas Crepusculares",
                "Criatura vulpina de pelagem prateada e múltiplas caudas etéreas, famosa por sua velocidade e sentidos aguçados.",
                List.of(
                        new DemonAttack("Avanço Fantasma", 1, "Corpo-a-Corpo • Veloz", "Salta rapidamente sobre o alvo com reflexos etéreos."),
                        new DemonAttack("Véu Ilusório", 2, "Suporte • Furtividade", "Dificulta que inimigos mirem no Invocador."),
                        new DemonAttack("Chama Fátua", 4, "Distância • Éter", "Lança esferas azuladas que perseguem o oponente.")
                ),
                Map.of(
                        'S', 0xFFCBD5E1,
                        'W', 0xFFF8FAFC,
                        'P', 0xFFA855F7,
                        'D', 0xFF64748B
                ),
                new String[]{
                        "................",
                        "...SS......SS...",
                        "...SWS....SWS...",
                        "....SWWWWWWS....",
                        "....SWPWWPWS....",
                        ".....SWWWWS.....",
                        "......SWWS......",
                        ".....SSSSSS.....",
                        "....SSSSSSSS....",
                        "...DSSSSSSSSWW..",
                        "....SS....SSWW..",
                        "................",
                        "................",
                        "................",
                        "................",
                        "................"
                }
        ));

        register(new DemonEntry(
                "the_summoner:canid",
                4,
                "Canid",
                3,
                "Sombra",
                "Planícies Sombrias do Éter",
                "Sabujo demoníaco musculoso de pelagem negra e presas luminosas. Um predador implacável usado por Invocadores de elite.",
                List.of(
                        new DemonAttack("Mordida Sombria", 1, "Corpo-a-Corpo • Alto Dano", "Abocanha o alvo com mandíbulas reforçadas pelo Éter."),
                        new DemonAttack("Uivo do Abismo", 3, "Controle • Medo", "Atordoa e enfraquece inimigos ao redor."),
                        new DemonAttack("Passo das Trevas", 5, "Mobilidade • Sombra", "Teleporta-se através das sombras para flanquear o inimigo.")
                ),
                Map.of(
                        'K', 0xFF1E293B,
                        'G', 0xFF334155,
                        'R', 0xFFEF4444,
                        'W', 0xFFE2E8F0
                ),
                new String[]{
                        "................",
                        "..KK........KK..",
                        "..KGK......KGK..",
                        "...KGGGGGGGGK...",
                        "...KGRGGGGGRK...",
                        "....KGGGGGGK....",
                        "....KWKWWKWK....",
                        "...KGGGGGGGGK...",
                        "..KKGGGGGGGGKK..",
                        "..K..KGGGGK..K..",
                        ".....KK..KK.....",
                        "................",
                        "................",
                        "................",
                        "................",
                        "................"
                }
        ));

        register(new DemonEntry(
                "the_summoner:gorgon",
                5,
                "Górgona",
                3,
                "Veneno & Terra",
                "Cavernas Profundas",
                "Demônio reptiliano de escamas esmeralda e olhar paralisante, capaz de secretar toxinas corrosivas.",
                List.of(
                        new DemonAttack("Presas Peçonhentas", 1, "Corpo-a-Corpo • Veneno", "Envenena o alvo continuamente após o golpe."),
                        new DemonAttack("Olhar Petrificante", 3, "Controle • Lentidão", "Imobiliza temporariamente quem encara seus olhos."),
                        new DemonAttack("Nuvem Tóxica", 5, "Área • Veneno", "Exala névoa venenosa ao redor.")
                ),
                Map.of(
                        'E', 0xFF10B981,
                        'D', 0xFF065F46,
                        'Y', 0xFFFACC15,
                        'P', 0xFF9333EA
                ),
                new String[]{
                        "................",
                        "....PE.PE.EP....",
                        "....DEEEEEED....",
                        "...DEEYEEYEED...",
                        "...DEEEEEEEED...",
                        "....DEPPPPED....",
                        ".....DEEEED.....",
                        "....DDEEEEDD....",
                        "...DD.DEED.DD...",
                        "......DEED......",
                        ".....DD..DD.....",
                        "................",
                        "................",
                        "................",
                        "................",
                        "................"
                }
        ));

        register(new DemonEntry(
                "the_summoner:gryphon",
                6,
                "Grifo",
                4,
                "Vento & Tempestade",
                "Picos Montanhosos",
                "Majestosa fera alada com corpo de leão e cabeça de águia dourada, símbolo dos nobres Invocadores de Hominum.",
                List.of(
                        new DemonAttack("Investida Aérea", 1, "Corpo-a-Corpo • Impacto", "Mergulha dos céus golpeando com garras afiadas."),
                        new DemonAttack("Vendaval Cortante", 3, "Distância • Vento", "Lança lâminas de ar comprimido ao bater as asas."),
                        new DemonAttack("Rugido dos Céus", 5, "Suporte • Impulso", "Concede velocidade e leveza ao Invocador.")
                ),
                Map.of(
                        'G', 0xFFF59E0B,
                        'Y', 0xFFFDE047,
                        'B', 0xFF92400E,
                        'W', 0xFFFEF3C7
                ),
                new String[]{
                        "................",
                        ".WW....GG....WW.",
                        "WWWW..GYYG..WWWW",
                        "WWWW.GYWWYG.WWWW",
                        ".WW..GYYYYG..WW.",
                        ".....BGGGGB.....",
                        "....BBGGGGBB....",
                        "...BB.BGGGB.BB..",
                        "......BGGGB.....",
                        ".....BB..BB.....",
                        "................",
                        "................",
                        "................",
                        "................",
                        "................",
                        "................"
                }
        ));

        register(new DemonEntry(
                "the_summoner:wyvern",
                7,
                "Serpe (Wyvern)",
                4,
                "Fogo & Ácido",
                "Desfiladeiros Vulcânicos",
                "Dragão bípede de couro blindado e cauda farpada, temido nos campos de batalha por sua resistência e baforada cáustica.",
                List.of(
                        new DemonAttack("Cauda Farpada", 1, "Corpo-a-Corpo • Alcance", "Varre os inimigos próximos com sua cauda espinhosa."),
                        new DemonAttack("Jato Cáustico", 3, "Distância • Ácido/Fogo", "Cospe uma rajada corrosiva que derrete armaduras."),
                        new DemonAttack("Voo Rasante", 5, "Área • Impacto", "Sobrevoa o campo incendiando o solo.")
                ),
                Map.of(
                        'T', 0xFF0F766E,
                        'C', 0xFF14B8A6,
                        'O', 0xFFF97316,
                        'Y', 0xFFFACC15
                ),
                new String[]{
                        "................",
                        "CC....TTTT....CC",
                        "CCC..TCYYCT..CCC",
                        "CCC..TCCCCT..CCC",
                        ".CC...TOOOT..CC.",
                        "......TCCCCT....",
                        ".....TTCCCCTT...",
                        "......TCCCCT....",
                        ".....TT.TT.TT...",
                        "........TT......",
                        ".......TTT......",
                        "................",
                        "................",
                        "................",
                        "................",
                        "................"
                }
        ));

        register(new DemonEntry(
                "the_summoner:phoenix",
                8,
                "Fênix",
                5,
                "Chama Primordial",
                "Núcleo do Éter Superior",
                "Ave lendária de fogo eterno, vinculada apenas aos maiores Invocadores da história. Capaz de renascer das próprias cinzas.",
                List.of(
                        new DemonAttack("Pluma Solar", 1, "Distância • Fogo Sagrado", "Dispara penas incandescentes que atravessam inimigos."),
                        new DemonAttack("Supernova", 3, "Área • Devastação", "Explode em chamas douradas purificadoras."),
                        new DemonAttack("Renascimento das Cinzas", 5, "Passivo • Imortalidade", "Restaura toda a vida ao cair em combate.")
                ),
                Map.of(
                        'O', 0xFFEA580C,
                        'Y', 0xFFFACC15,
                        'W', 0xFFFEF9C3,
                        'R', 0xFFDC2626
                ),
                new String[]{
                        ".......YY.......",
                        "RR....YWWY....RR",
                        "ORR..YWWWWY..RRO",
                        "OORR.YWWWWY.RROO",
                        ".OOR.RYYYYR.ROO.",
                        "..OR..ROOR..RO..",
                        "......ROOR......",
                        ".....RROORR.....",
                        "....YR.YY.RY....",
                        "...YY..YY..YY...",
                        "................",
                        "................",
                        "................",
                        "................",
                        "................",
                        "................"
                }
        ));
    }

    private static void register(DemonEntry entry) {
        ENTRIES.put(entry.id(), entry);
    }

    public static List<DemonEntry> getAll() {
        return List.copyOf(ENTRIES.values());
    }

    public static DemonEntry getById(String id) {
        return ENTRIES.get(id);
    }

    public static Map<String, DemonEntry> getMap() {
        return Collections.unmodifiableMap(ENTRIES);
    }
}
