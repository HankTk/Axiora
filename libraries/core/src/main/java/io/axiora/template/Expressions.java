/*
 * Axiora | Expressions.java
 * Parses and evaluates template expressions.
 */

package io.axiora.template;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** A small expression interpreter. No JS engine or arbitrary Java evaluation. */
final class Expressions
{
    @FunctionalInterface
    interface Expr
    {
        Object evaluate(BindingContext context);
    }

    @FunctionalInterface
    interface Action
    {
        void invoke(BindingContext context);
    }

    static Expr compile(String source)
    {
        Parser parser = new Parser(source);
        Expr result = parser.expression();
        parser.end();
        return result;
    }

    static Action compileAction(String source)
    {
        Parser parser = new Parser(source);
        String method = parser.identifier();
        parser.require("(");
        List<Expr> args = parser.arguments();
        parser.end();
        return context -> context.invokeAction(method, evaluate(args, context));
    }

    static boolean truth(Object value)
    {
        if (value == null)
        {
            return false;
        }
        if (value instanceof Boolean b)
        {
            return b;
        }
        if (value instanceof Number n)
        {
            return n.doubleValue() != 0;
        }
        if (value instanceof String s)
        {
            return !s.isEmpty();
        }
        return true;
    }

    static String text(Object value)
    {
        return value == null ? "" : String.valueOf(value);
    }

    private static List<Object> evaluate(List<Expr> expressions, BindingContext context)
    {
        List<Object> values = new ArrayList<>();
        for (Expr expression : expressions)
        {
            values.add(expression.evaluate(context));
        }
        return values;
    }

    private static boolean equal(Object first, Object second)
    {
        if (first instanceof Number a && second instanceof Number b)
        {
            return Double.compare(a.doubleValue(), b.doubleValue()) == 0;
        }
        return Objects.equals(first, second);
    }

    private static int compare(Object first, Object second)
    {
        if (first instanceof Number a && second instanceof Number b)
        {
            return Double.compare(a.doubleValue(), b.doubleValue());
        }
        if (first instanceof String a && second instanceof String b)
        {
            return a.compareTo(b);
        }
        throw new IllegalArgumentException("Comparison requires two numbers or two strings");
    }

    private static final class Parser
    {
        private final String source;
        private int position;

        Parser(String source)
        {
            this.source = source;
        }

        Expr expression()
        {
            return or();
        }

        Expr or()
        {
            Expr left = and();
            while (take("||"))
            {
                Expr a = left, b = and();
                left = ctx -> truth(a.evaluate(ctx)) || truth(b.evaluate(ctx));
            }
            return left;
        }

        Expr and()
        {
            Expr left = equality();
            while (take("&&"))
            {
                Expr a = left, b = equality();
                left = ctx -> truth(a.evaluate(ctx)) && truth(b.evaluate(ctx));
            }
            return left;
        }

        Expr equality()
        {
            Expr left = comparison();
            while (true)
            {
                if (take("=="))
                {
                    Expr a = left, b = comparison();
                    left = ctx -> equal(a.evaluate(ctx), b.evaluate(ctx));
                }
                else if (take("!="))
                {
                    Expr a = left, b = comparison();
                    left = ctx -> !equal(a.evaluate(ctx), b.evaluate(ctx));
                }
                else
                {
                    return left;
                }
            }
        }

        Expr comparison()
        {
            Expr left = unary();
            while (true)
            {
                String op = null;
                for (String candidate : List.of(">=", "<=", ">", "<"))
                {
                    if (take(candidate))
                    {
                        op = candidate;
                        break;
                    }
                }
                if (op == null)
                {
                    return left;
                }
                Expr a = left, b = unary();
                String operator = op;
                left = ctx ->
                {
                    int order = compare(a.evaluate(ctx), b.evaluate(ctx));
                    return switch (operator)
                    {
                        case ">=" -> order >= 0;
                        case "<=" -> order <= 0;
                        case ">" -> order > 0;
                        case "<" -> order < 0;
                        default -> throw new IllegalStateException(operator);
                    };
                };
            }
        }

        Expr unary()
        {
            if (take("!"))
            {
                Expr child = unary();
                return ctx -> !truth(child.evaluate(ctx));
            }
            return primary();
        }

        Expr primary()
        {
            skip();
            Expr result;
            if (take("("))
            {
                result = expression();
                require(")");
            }
            else if (position < source.length() && (source.charAt(position) == '\'' || source.charAt(position) == '"'))
            {
                String value = string();
                result = ctx -> value;
            }
            else if (position < source.length() && (Character.isDigit(source.charAt(position)) || source.charAt(position) == '-'))
            {
                int start = position++;
                while (position < source.length() && Character.isDigit(source.charAt(position)))
                {
                    position++;
                }
                if (position + 1 < source.length() && source.charAt(position) == '.'
                        && Character.isDigit(source.charAt(position + 1)))
                {
                    position++;
                    while (position < source.length() && Character.isDigit(source.charAt(position)))
                    {
                        position++;
                    }
                }
                String literal = source.substring(start, position);
                Number value;
                if (literal.contains("."))
                {
                    value = Double.valueOf(literal);
                }
                else
                {
                    value = Integer.valueOf(literal);
                }
                result = ctx -> value;
            }
            else
            {
                String name = identifier();
                result = switch (name)
                {
                    case "true" -> ctx -> true;
                    case "false" -> ctx -> false;
                    case "null" -> ctx -> null;
                    default ->
                    {
                        if (take("("))
                        {
                            List<Expr> args = arguments();
                            yield ctx -> ctx.callValue(name, evaluate(args, ctx));
                        }
                        yield ctx -> ctx.read(name);
                    }
                };
            }

            while (take("."))
            {
                String name = identifier();
                Expr target = result;
                if (take("("))
                {
                    List<Expr> args = arguments();
                    result = ctx -> BindingContext.memberCall(target.evaluate(ctx), name, evaluate(args, ctx));
                }
                else
                {
                    result = ctx -> BindingContext.property(target.evaluate(ctx), name);
                }
            }
            return result;
        }

        List<Expr> arguments()
        {
            List<Expr> args = new ArrayList<>();
            if (take(")"))
            {
                return args;
            }
            do
            {
                args.add(expression());
            }
            while (take(","));
            require(")");
            return args;
        }

        String string()
        {
            char quote = source.charAt(position++);
            StringBuilder value = new StringBuilder();
            while (position < source.length())
            {
                char c = source.charAt(position++);
                if (c == quote)
                {
                    return value.toString();
                }
                if (c == '\\' && position < source.length())
                {
                    char escaped = source.charAt(position++);
                    value.append(switch (escaped)
                    {
                        case 'n' -> '\n';
                        case 't' -> '\t';
                        default -> escaped;
                    });
                }
                else
                {
                    value.append(c);
                }
            }
            throw error("Unclosed string");
        }

        String identifier()
        {
            skip();
            if (position >= source.length() || !Character.isJavaIdentifierStart(source.charAt(position)))
            {
                throw error("Expected identifier");
            }
            int start = position++;
            while (position < source.length() && Character.isJavaIdentifierPart(source.charAt(position)))
            {
                position++;
            }
            return source.substring(start, position);
        }

        void skip()
        {
            while (position < source.length() && Character.isWhitespace(source.charAt(position)))
            {
                position++;
            }
        }

        boolean take(String token)
        {
            skip();
            if (!source.startsWith(token, position))
            {
                return false;
            }
            position += token.length();
            return true;
        }

        void require(String token)
        {
            if (!take(token))
            {
                throw error("Expected '" + token + "'");
            }
        }

        void end()
        {
            skip();
            if (position != source.length())
            {
                throw error("Unexpected input");
            }
        }

        IllegalArgumentException error(String message)
        {
            return new IllegalArgumentException(message + " at " + position + " in: " + source);
        }
    }
}
