package org.develnext.jphp.core.syntax.generators;

import org.develnext.jphp.core.syntax.SyntaxAnalyzer;
import org.develnext.jphp.core.tokenizer.token.Token;
import org.develnext.jphp.core.tokenizer.token.expr.BraceExprToken;
import org.develnext.jphp.core.tokenizer.token.expr.operator.AmpersandRefToken;
import org.develnext.jphp.core.tokenizer.token.expr.operator.ArgumentUnpackExprToken;
import org.develnext.jphp.core.tokenizer.token.expr.operator.OrExprToken;
import org.develnext.jphp.core.tokenizer.token.expr.operator.ValueIfElseToken;
import org.develnext.jphp.core.tokenizer.token.expr.value.NameToken;
import org.develnext.jphp.core.tokenizer.token.expr.value.NullExprToken;
import org.develnext.jphp.core.tokenizer.token.expr.value.SelfExprToken;
import org.develnext.jphp.core.tokenizer.token.expr.value.ParentExprToken;
import org.develnext.jphp.core.tokenizer.token.expr.value.StaticExprToken;
import org.develnext.jphp.core.tokenizer.token.expr.value.VariableExprToken;
import php.runtime.common.HintType;
import php.runtime.reflection.support.TypeDescriptor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;

/** Parses PHP declaration types without leaking parser tokens into runtime metadata. */
public class TypeHintGenerator extends Generator<Token> {
    public enum Usage {
        PARAMETER,
        RETURN,
        PROPERTY
    }

    public static final class Result {
        private final TypeDescriptor descriptor;
        private final Token next;

        private Result(TypeDescriptor descriptor, Token next) {
            this.descriptor = descriptor;
            this.next = next;
        }

        public TypeDescriptor getDescriptor() {
            return descriptor;
        }

        public Token getNext() {
            return next;
        }
    }

    private static final class Member {
        private final TypeDescriptor descriptor;
        private final Token next;
        private final boolean parenthesizedIntersection;

        private Member(TypeDescriptor descriptor, Token next, boolean parenthesizedIntersection) {
            this.descriptor = descriptor;
            this.next = next;
            this.parenthesizedIntersection = parenthesizedIntersection;
        }
    }

    public TypeHintGenerator(SyntaxAnalyzer analyzer) {
        super(analyzer);
    }

    @Override
    public boolean isAutomatic() {
        return false;
    }

    public Result parse(Token first, ListIterator<Token> iterator, Usage usage) {
        if (first instanceof ValueIfElseToken) {
            Token atomic = nextTokenSensitive(iterator);
            Member member = parseAtomic(atomic, iterator, usage);
            if (member.descriptor.getKind() == TypeDescriptor.Kind.BUILTIN
                    && (member.descriptor.getBuiltinType() == HintType.NULL
                    || member.descriptor.getBuiltinType() == HintType.MIXED
                    || member.descriptor.getBuiltinType() == HintType.NEVER)) {
                unexpectedToken(atomic, "nullable non-void type");
            }
            if (isUnion(member.next) || isIntersection(member.next, iterator, usage)) {
                unexpectedToken(member.next, "single nullable type");
            }
            return new Result(TypeDescriptor.nullable(member.descriptor), member.next);
        }

        Member firstMember = parseMember(first, iterator, usage, false);
        Token next = firstMember.next;

        if (isIntersection(next, iterator, usage)) {
            if (firstMember.parenthesizedIntersection) {
                unexpectedToken(next);
            }
            List<TypeDescriptor> members = new ArrayList<TypeDescriptor>();
            members.add(firstMember.descriptor);
            while (isIntersection(next, iterator, usage)) {
                Token atomic = nextTokenSensitive(iterator);
                Member member = parseAtomic(atomic, iterator, usage);
                members.add(member.descriptor);
                next = member.next;
            }
            validateIntersection(members, first);
            if (isUnion(next)) {
                // PHP only permits intersections inside a union when parenthesized.
                unexpectedToken(next, "parenthesized intersection in DNF type");
            }
            return new Result(TypeDescriptor.intersection(members), next);
        }

        if (isUnion(next)) {
            List<TypeDescriptor> members = new ArrayList<TypeDescriptor>();
            members.add(firstMember.descriptor);
            do {
                Token memberStart = nextTokenSensitive(iterator);
                Member member = parseMember(memberStart, iterator, usage, true);
                members.add(member.descriptor);
                next = member.next;
            } while (isUnion(next));

            validateUnion(members, first);
            return new Result(TypeDescriptor.union(members), next);
        }

        if (firstMember.parenthesizedIntersection) {
            unexpectedToken(first, "DNF union member");
        }
        return new Result(firstMember.descriptor, next);
    }

    private Member parseMember(Token first, ListIterator<Token> iterator, Usage usage, boolean unionMember) {
        if (!isOpenedBrace(first, BraceExprToken.Kind.SIMPLE)) {
            Member atomic = parseAtomic(first, iterator, usage);
            if (isIntersection(atomic.next, iterator, usage) && unionMember) {
                unexpectedToken(atomic.next, "parenthesized intersection in DNF type");
            }
            return atomic;
        }

        List<TypeDescriptor> intersection = new ArrayList<TypeDescriptor>();
        Token current = nextTokenSensitive(iterator);
        Member member = parseAtomic(current, iterator, usage);
        intersection.add(member.descriptor);
        Token next = member.next;
        while (next instanceof AmpersandRefToken) {
            current = nextTokenSensitive(iterator);
            member = parseAtomic(current, iterator, usage);
            intersection.add(member.descriptor);
            next = member.next;
        }

        if (!isClosedBrace(next, BraceExprToken.Kind.SIMPLE)) {
            unexpectedToken(next, ")");
        }
        if (intersection.size() < 2) {
            unexpectedToken(first, "intersection type");
        }
        validateIntersection(intersection, first);
        return new Member(TypeDescriptor.intersection(intersection), nextToken(iterator), true);
    }

    private Member parseAtomic(Token token, ListIterator<Token> iterator, Usage usage) {
        TypeDescriptor descriptor;
        if (token instanceof StaticExprToken) {
            if (usage != Usage.RETURN || analyzer.getClazz() == null) {
                unexpectedToken(token, "static return type");
            }
            descriptor = TypeDescriptor.builtin(HintType.STATIC);
        } else if (token instanceof SelfExprToken) {
            if (analyzer.getClazz() == null || analyzer.getClazz().isTrait()) {
                descriptor = TypeDescriptor.builtin(HintType.SELF);
            } else {
                descriptor = TypeDescriptor.className(analyzer.getClazz().getFulledName());
            }
        } else if (token instanceof ParentExprToken) {
            if (analyzer.getClazz() == null || analyzer.getClazz().getExtend() == null) {
                unexpectedToken(token, "parent type in a derived class");
            }
            descriptor = TypeDescriptor.className(analyzer.getClazz().getExtend().getName().getName());
        } else if (token instanceof NullExprToken) {
            descriptor = TypeDescriptor.builtin(HintType.NULL);
        } else if (token instanceof NameToken) {
            String source = ((NameToken) token).getName();
            HintType builtin = builtin(source);
            if (builtin == null && "never".equalsIgnoreCase(source)) builtin = HintType.NEVER;
            descriptor = builtin == null
                    ? TypeDescriptor.className(analyzer.getRealName((NameToken) token).getName())
                    : TypeDescriptor.builtin(builtin);
        } else {
            unexpectedToken(token, "type name");
            return null;
        }

        validateAtomic(descriptor, token, usage);
        return new Member(descriptor, nextToken(iterator), false);
    }

    private HintType builtin(String source) {
        String name = source.toLowerCase();
        if ("integer".equals(name)) return HintType.INT;
        if ("double".equals(name)) return HintType.DOUBLE;
        if ("boolean".equals(name)) return HintType.BOOLEAN;
        if ("number".equals(name) || "scalar".equals(name)) return HintType.NUMBER;
        return HintType.of(name);
    }

    private void validateAtomic(TypeDescriptor descriptor, Token token, Usage usage) {
        if (descriptor.getKind() != TypeDescriptor.Kind.BUILTIN) {
            return;
        }
        HintType type = descriptor.getBuiltinType();
        if (usage != Usage.RETURN && type == HintType.VOID) {
            unexpectedToken(token, "non-void type");
        }
        if (type == HintType.NEVER && usage != Usage.RETURN) {
            unexpectedToken(token, "never return type");
        }
        if (type == HintType.STATIC && usage != Usage.RETURN) {
            unexpectedToken(token, "static return type");
        }
        if (usage == Usage.PROPERTY && (type == HintType.CALLABLE || type == HintType.VOID
                || type == HintType.NEVER || type == HintType.STATIC)) {
            unexpectedToken(token, "valid property type");
        }
    }

    private void validateIntersection(List<TypeDescriptor> members, Token token) {
        Set<String> seen = new HashSet<String>();
        for (TypeDescriptor member : members) {
            if (member.getKind() != TypeDescriptor.Kind.CLASS) {
                unexpectedToken(token, "class or interface intersection member");
            }
            String key = member.toString().toLowerCase();
            if (!seen.add(key)) {
                unexpectedToken(token, "non-redundant intersection type");
            }
        }
    }

    private void validateUnion(List<TypeDescriptor> members, Token token) {
        Set<String> seen = new HashSet<String>();
        boolean nullableMember = false;
        for (TypeDescriptor member : members) {
            if (member.getKind() == TypeDescriptor.Kind.BUILTIN
                    && member.getBuiltinType() == HintType.VOID) {
                unexpectedToken(token, "non-void union member");
            }
            if (member.getKind() == TypeDescriptor.Kind.BUILTIN
                    && member.getBuiltinType() == HintType.NEVER) {
                unexpectedToken(token, "standalone never type");
            }
            if (member.getKind() == TypeDescriptor.Kind.NULLABLE) {
                unexpectedToken(token, "T|null instead of nullable union member");
            }
            if (member.getKind() == TypeDescriptor.Kind.BUILTIN
                    && member.getBuiltinType() == HintType.MIXED) {
                unexpectedToken(token, "standalone mixed type");
            }
            String key = member.toString().toLowerCase();
            if (!seen.add(key)) {
                unexpectedToken(token, "non-redundant union type");
            }
            if (member.allowsNull()) {
                if (nullableMember) {
                    unexpectedToken(token, "single null union member");
                }
                nullableMember = true;
            }
        }
    }

    private boolean isUnion(Token token) {
        return token instanceof OrExprToken;
    }

    private boolean isIntersection(Token token, ListIterator<Token> iterator, Usage usage) {
        if (!(token instanceof AmpersandRefToken)) {
            return false;
        }
        if (usage != Usage.PARAMETER) {
            return true;
        }
        Token after = nextTokenAndPrev(iterator);
        return !(after instanceof VariableExprToken || after instanceof ArgumentUnpackExprToken);
    }

    @Override
    public Token getToken(Token current, ListIterator<Token> iterator) {
        return current;
    }
}
