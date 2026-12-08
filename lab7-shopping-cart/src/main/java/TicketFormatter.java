import java.util.List;

final class TicketFormatter {
static String format(List<String[]> lines, String[] footer) {
        String[] header = {"#", "Item", "Price", "Quan.", "Discount", "Total"};
        int[] align = {1, -1, 1, 1, 1, 1};
        int[] width = new int[6];
        for (String[] line : lines) adjustColumnWidth(width, line);
        adjustColumnWidth(width, header);
        adjustColumnWidth(width, footer);
        int lineLength = width.length - 1;
        for (int w : width) lineLength += w;
        StringBuilder sb = new StringBuilder();
        appendFormattedLine(sb, header, align, width, true);
        appendSeparator(sb, lineLength);
        for (String[] line : lines) appendFormattedLine(sb, line, align, width, true);
        if (lines.size() > 0) appendSeparator(sb, lineLength);
        appendFormattedLine(sb, footer, align, width, false);
        return sb.toString();
    }

static void appendFormatted(StringBuilder sb, String value, int align, int width){
        if (value.length() > width)
            value = value.substring(0,width);
        int before = (align == 0)
                     ? (width - value.length()) / 2
                     : (align == -1) ? 0 : width - value.length();
        int after = width - value.length() - before;
        while (before-- > 0)
            sb.append(" ");
        sb.append(value);
        while (after-- > 0)
            sb.append(" ");
        sb.append(" ");
   }

private static void appendSeparator(StringBuilder sb, int lineLength) {
        sb.append("-".repeat(lineLength)).append("\n");
    }

private static void adjustColumnWidth(int[] width, String[] columns) {
        for (int i = 0; i < width.length; i++) {
            width[i] = Math.max(width[i], columns[i].length());
        }
    }

private static void appendFormattedLine(StringBuilder sb, String[] row,
            int[] align, int[] widths, boolean newline) {
        for (int i = 0; i < row.length; i++) {
            appendFormatted(sb, row[i], align[i], widths[i]);
        }
        if (newline) sb.append("\n");
    }
}
