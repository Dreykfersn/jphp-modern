package org.develnext.jphp.core.syntax.generators;

import org.develnext.jphp.core.syntax.SyntaxAnalyzer;
import org.develnext.jphp.core.syntax.generators.manually.SimpleExprGenerator;
import org.develnext.jphp.core.tokenizer.TokenMeta;
import org.develnext.jphp.core.tokenizer.token.Token;
import org.develnext.jphp.core.tokenizer.token.expr.BackslashExprToken;
import org.develnext.jphp.core.tokenizer.token.expr.BraceExprToken;
import org.develnext.jphp.core.tokenizer.token.expr.CommaToken;
import org.develnext.jphp.core.tokenizer.token.expr.value.CallExprToken;
import org.develnext.jphp.core.tokenizer.token.expr.value.FulledNameToken;
import org.develnext.jphp.core.tokenizer.token.expr.value.NameToken;
import org.develnext.jphp.core.tokenizer.token.stmt.AttributeStmtToken;
import org.develnext.jphp.core.tokenizer.token.stmt.ExprStmtToken;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

public class AttributeGenerator extends Generator<AttributeStmtToken> {
    public AttributeGenerator(SyntaxAnalyzer analyzer) {
        super(analyzer);
    }

    @Override
    public AttributeStmtToken getToken(Token current, ListIterator<Token> iterator) {
        if (!(current instanceof AttributeStmtToken)) return null;

        AttributeStmtToken result = (AttributeStmtToken) current;
        List<AttributeStmtToken.Item> items = new ArrayList<AttributeStmtToken.Item>();
        while (true) {
            Token first = nextTokenSensitive(iterator);
            boolean absolute = false;
            if (first instanceof BackslashExprToken) {
                absolute = true;
                first = nextTokenSensitive(iterator);
            }
            if (!(first instanceof NameToken)) unexpectedToken(first, "attribute name");

            List<NameToken> parts = new ArrayList<NameToken>();
            parts.add((NameToken) first);
            while (iterator.hasNext()) {
                Token separator = nextTokenAndPrev(iterator);
                if (!(separator instanceof BackslashExprToken)) break;
                iterator.next();
                Token part = nextTokenSensitive(iterator);
                if (!(part instanceof NameToken)) unexpectedToken(part, "attribute name");
                parts.add((NameToken) part);
            }

            StringBuilder rawName = new StringBuilder(absolute ? "\\" : "");
            for (int i = 0; i < parts.size(); i++) {
                if (i > 0) rawName.append('\\');
                rawName.append(parts.get(i).getName());
            }
            FulledNameToken parsedName = new FulledNameToken(TokenMeta.of(rawName.toString(), first));
            FulledNameToken name = analyzer.getRealName(parsedName);

            List<ExprStmtToken> arguments = new ArrayList<ExprStmtToken>();
            List<String> argumentNames = new ArrayList<String>();
            Token next = nextToken(iterator);
            if (isOpenedBrace(next, BraceExprToken.Kind.SIMPLE)) {
                CallExprToken call = analyzer.generator(SimpleExprGenerator.class)
                        .processCall(name, next, iterator);
                arguments.addAll(call.getParameters());
                argumentNames.addAll(call.getParameterNames());
                next = nextToken(iterator);
            }
            items.add(new AttributeStmtToken.Item(name, arguments, argumentNames));

            if (isClosedBrace(next, BraceExprToken.Kind.ARRAY)) break;
            if (!(next instanceof CommaToken)) unexpectedToken(next, "]");
        }

        result.setItems(items);
        return result;
    }
}
