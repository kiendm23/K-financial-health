package com.fianceapp.api.common.formula;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Function;

/** A bounded arithmetic grammar; never executes scripts or method calls. */
public final class ArithmeticExpression {
    public static final int MAX_LENGTH = 4096;
    public static final int MAX_TOKENS = 256;
    private static final MathContext PRECISION = MathContext.DECIMAL128;

    private ArithmeticExpression() {}

    public static Parsed parse(String expression) {
        if (expression == null || expression.isBlank() || expression.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Biểu thức cần có nội dung và tối đa 4096 ký tự");
        }
        Parser parser = new Parser(expression);
        Node root = parser.sum();
        parser.spaces();
        if (parser.position != expression.length()) throw parser.error("Thiếu phép toán hoặc có ký tự không được hỗ trợ");
        return new Parsed(root, Set.copyOf(parser.variables));
    }

    public record Parsed(Node root, Set<String> variables) {
        public BigDecimal evaluate(Function<String, BigDecimal> values) {
            return root.evaluate(values);
        }
    }

    public interface Node {
        BigDecimal evaluate(Function<String, BigDecimal> values);
    }

    private record NumberNode(BigDecimal value) implements Node {
        public BigDecimal evaluate(Function<String, BigDecimal> values) { return value; }
    }

    private record VariableNode(String name) implements Node {
        public BigDecimal evaluate(Function<String, BigDecimal> values) {
            BigDecimal value = values.apply(name);
            if (value == null) throw new IllegalArgumentException("Thiếu dữ liệu đầu vào: " + name);
            return value;
        }
    }

    private record UnaryNode(boolean negative, Node operand) implements Node {
        public BigDecimal evaluate(Function<String, BigDecimal> values) {
            BigDecimal value = operand.evaluate(values);
            return negative ? value.negate(PRECISION) : value;
        }
    }

    private record BinaryNode(char operator, Node left, Node right) implements Node {
        public BigDecimal evaluate(Function<String, BigDecimal> values) {
            BigDecimal a = left.evaluate(values), b = right.evaluate(values);
            return switch (operator) {
                case '+' -> a.add(b, PRECISION);
                case '-' -> a.subtract(b, PRECISION);
                case '*' -> a.multiply(b, PRECISION);
                case '/' -> {
                    if (b.signum() == 0) throw new IllegalArgumentException("Không thể tính công thức vì mẫu số bằng 0");
                    yield a.divide(b, PRECISION);
                }
                default -> throw new IllegalArgumentException("Phép toán không được hỗ trợ");
            };
        }
    }

    private static final class Parser {
        private final String text;
        private final Set<String> variables = new LinkedHashSet<>();
        private int position, tokens, depth;

        private Parser(String text) { this.text = text; }

        private Node sum() {
            Node result = product();
            while (true) {
                spaces();
                if (!at('+') && !at('-')) return result;
                char operator = text.charAt(position++); token();
                result = new BinaryNode(operator, result, product());
            }
        }

        private Node product() {
            Node result = atom();
            while (true) {
                spaces();
                if (!at('*') && !at('/')) return result;
                char operator = text.charAt(position++); token();
                result = new BinaryNode(operator, result, atom());
            }
        }

        private Node atom() {
            spaces();
            if (++depth > 32) throw error("Công thức lồng quá nhiều lớp");
            try {
                if (at('+') || at('-')) {
                    boolean negative = text.charAt(position++) == '-'; token();
                    return new UnaryNode(negative, atom());
                }
                if (at('(')) {
                    position++; token();
                    Node result = sum(); spaces();
                    if (!at(')')) throw error("Thiếu dấu đóng ngoặc");
                    position++; token(); return result;
                }
                int start = position;
                if (position < text.length() && letter(text.charAt(position))) {
                    while (position < text.length() && (letter(text.charAt(position)) || digit(text.charAt(position)))) position++;
                    token(); String name = text.substring(start, position); variables.add(name);
                    return new VariableNode(name);
                }
                boolean decimal = false, digits = false;
                while (position < text.length()) {
                    char character = text.charAt(position);
                    if (digit(character)) digits = true;
                    else if (character == '.' && !decimal) decimal = true;
                    else break;
                    position++;
                }
                if (!digits) throw error("Cần một dữ liệu đầu vào, số hoặc dấu mở ngoặc");
                if (position - start > 32) throw error("Một số chỉ được có tối đa 32 ký tự");
                token(); return new NumberNode(new BigDecimal(text.substring(start, position)));
            } finally { depth--; }
        }

        private void token() {
            if (++tokens > MAX_TOKENS) throw error("Công thức chỉ được có tối đa 256 thành phần");
        }
        private void spaces() { while (position < text.length() && Character.isWhitespace(text.charAt(position))) position++; }
        private boolean at(char character) { return position < text.length() && text.charAt(position) == character; }
        private static boolean letter(char c) { return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c == '_'; }
        private static boolean digit(char c) { return c >= '0' && c <= '9'; }
        private IllegalArgumentException error(String message) { return new IllegalArgumentException(message + " (vị trí " + (position + 1) + ")"); }
    }
}
