package util;

/** Escapes user-supplied text before it is printed into a page. */
public final class Html {
    private Html() {}

    public static String esc(Object o) {
        if (o == null) return "";
        String s = String.valueOf(o);
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (char c : s.toCharArray()) {
            switch (c) {
                case '&': sb.append("&amp;"); break;
                case '<': sb.append("&lt;"); break;
                case '>': sb.append("&gt;"); break;
                case '"': sb.append("&quot;"); break;
                case '\'': sb.append("&#39;"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Returns the URL only if it is a plain http(s) link, otherwise "#". */
    public static String url(Object o) {
        String s = o == null ? "" : String.valueOf(o).trim();
        String l = s.toLowerCase();
        return (l.startsWith("https://") || l.startsWith("http://")) ? esc(s) : "#";
    }
}
