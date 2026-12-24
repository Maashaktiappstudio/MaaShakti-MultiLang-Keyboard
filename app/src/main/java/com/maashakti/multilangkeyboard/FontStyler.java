package com.maashakti.multilangkeyboard;

public class FontStyler {

    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private static final String BOLD_LOWER = "𝐚𝐛𝐜𝐝𝐞𝐟𝐠𝐡𝐢𝐣𝐤𝐥𝐦𝐧𝐨𝐩𝐪𝐫𝐬𝐭𝐮𝐯𝐰𝐱𝐲𝐳";
    private static final String BOLD_UPPER = "𝐀𝐁𝐂𝐃𝐄𝐅𝐆𝐇𝐈𝐉𝐊𝐋𝐌𝐍𝐎𝐏𝐐𝐑𝐒𝐓𝐔𝐕𝐖𝐗𝐘𝐙";

    private static final String ITALIC_LOWER = "𝑎𝑏𝑐𝑑𝑒𝑓𝑔ℎ𝑖𝑗𝑘𝑙𝑚𝑛𝑜𝑝𝑞𝑟𝑠𝑡𝑢𝑣𝑤𝑥𝑦𝑧";
    private static final String ITALIC_UPPER = "𝐴𝐵𝐶𝐷𝐸𝐹𝐺𝐻𝐼𝐽𝐾𝐿𝑀𝑁𝑂𝑃𝑄𝑅𝑆𝑇𝑈𝑉𝑊𝑋𝑌𝑍";

    private static final String SCRIPT_LOWER = "𝒶𝒷𝒸𝒹𝑒𝒻𝑔𝒽𝒾𝒿𝓀𝓁𝓂𝓃𝑜𝓅𝓆𝓇𝓈𝓉𝓊𝓋𝓌𝓍𝓎𝓏";
    private static final String SCRIPT_UPPER = "𝒜𝐵𝒞𝒟𝐸𝐹𝒢𝐻𝐼𝒥𝒦𝐿𝑀𝒩𝒪𝒫𝒬𝑅𝒮𝒯𝒰𝒱𝒲𝒳𝒴𝒵";

    private static final String OUTLINE_LOWER = "𝕒𝕓𝕔𝕕𝕖𝕗𝕘𝕙𝕚𝕛𝕜𝕝𝕞𝕟𝕠𝕡𝕢𝕣𝕤𝕥𝕦𝕧𝕨𝕩𝕪𝕫";
    private static final String OUTLINE_UPPER = "𝔸𝔹ℂ𝔻𝔼𝔽𝔾ℍ𝕀𝕁𝕂𝕃𝕄ℕ𝕆ℙℚℝ𝕊𝕋𝕌𝕍𝕎𝕏𝕐ℤ";

    private static final String MONO_LOWER = "𝚊𝚋𝚌𝚍𝚎𝚏𝚐𝚑𝚒𝚓𝚔𝚕𝚖𝚗𝚘𝚙𝚚𝚛𝚜𝚝𝚞𝚟𝚠𝚡𝚢𝚣";
    private static final String MONO_UPPER = "𝙰𝙱𝙲𝙳𝙴𝙵𝙶𝙷𝙸𝙹𝙺𝙻𝙼𝙽𝙾𝙿𝚀𝚁𝚂𝚃𝚄𝚅𝚆𝚇𝚈𝚉";

    private static final String GOTHIC_LOWER = "𝔞𝔟𝔠𝔡𝔢𝔣𝔤𝔥𝔦𝔧𝔨𝔩𝔪𝔫𝔬𝔭𝔮𝔯𝔰𝔱𝔲𝔳𝔴𝔵𝔶𝔷";
    private static final String GOTHIC_UPPER = "𝔄𝔅ℭ𝔇𝔈𝔉𝔊ℌℑ𝔍𝔎𝔏𝔐𝔑𝔒𝔓𝔔ℜ𝔖𝔗𝔘𝔙𝔚𝔛𝔜ℨ";

    private static final String CIRCLED_LOWER = "ⓐⓑⓒⓓⓔⓕⓖⓗⓘⓙⓚⓛⓜⓝⓞⓟⓠⓡⓢⓣⓤⓥⓦⓧⓨⓩ";
    private static final String CIRCLED_UPPER = "ⒶⒷⒸⒹⒺⒻⒼⒽⒾⒿⓀⓁⓂⓃⓄⓅⓆⓇⓈⓉⓊⓋⓌⓍⓎⓏ";

    public static String stylize(String input, String style) {
        if (input == null || input.isEmpty() || "DEFAULT".equals(style)) return input;
        if ("CAPITAL".equals(style)) return input.toUpperCase();

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            String mapped = mapChar(c, style);
            if (mapped != null) sb.append(mapped);
            else sb.append(c);
        }
        return sb.toString();
    }

    private static String codePointAtIndex(String src, int index) {
        int cp = src.codePointAt(src.offsetByCodePoints(0, index));
        return new String(Character.toChars(cp));
    }

    private static String mapChar(char c, String style) {
        int idxL = LOWER.indexOf(c);
        int idxU = UPPER.indexOf(c);
        if (idxL < 0 && idxU < 0) return null;

        try {
            if ("BOLD".equals(style)) {
                return idxL >= 0 ? codePointAtIndex(BOLD_LOWER, idxL) : codePointAtIndex(BOLD_UPPER, idxU);
            } else if ("ITALIC".equals(style)) {
                return idxL >= 0 ? codePointAtIndex(ITALIC_LOWER, idxL) : codePointAtIndex(ITALIC_UPPER, idxU);
            } else if ("WRITTEN".equals(style)) {
                return idxL >= 0 ? codePointAtIndex(SCRIPT_LOWER, idxL) : codePointAtIndex(SCRIPT_UPPER, idxU);
            } else if ("OUTLINE".equals(style)) {
                return idxL >= 0 ? codePointAtIndex(OUTLINE_LOWER, idxL) : codePointAtIndex(OUTLINE_UPPER, idxU);
            } else if ("MONO".equals(style)) {
                return idxL >= 0 ? codePointAtIndex(MONO_LOWER, idxL) : codePointAtIndex(MONO_UPPER, idxU);
            } else if ("GOTHIC".equals(style)) {
                return idxL >= 0 ? codePointAtIndex(GOTHIC_LOWER, idxL) : codePointAtIndex(GOTHIC_UPPER, idxU);
            } else if ("CIRCLED".equals(style)) {
                return idxL >= 0 ? codePointAtIndex(CIRCLED_LOWER, idxL) : codePointAtIndex(CIRCLED_UPPER, idxU);
            }
        } catch (Exception ignored) {}
        return null;
    }
}
