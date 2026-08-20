package org.develnext.jphp.core.tokenizer.token.stmt;

import org.develnext.jphp.core.tokenizer.TokenMeta;
import org.develnext.jphp.core.tokenizer.TokenType;
import org.develnext.jphp.core.tokenizer.token.expr.value.FulledNameToken;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AttributeStmtToken extends StmtToken {
    public static final class Item {
        private final FulledNameToken name;
        private final List<ExprStmtToken> arguments;
        private final List<String> argumentNames;

        public Item(FulledNameToken name, List<ExprStmtToken> arguments, List<String> argumentNames) {
            this.name = name;
            this.arguments = Collections.unmodifiableList(new ArrayList<ExprStmtToken>(arguments));
            this.argumentNames = Collections.unmodifiableList(new ArrayList<String>(argumentNames));
        }

        public FulledNameToken getName() { return name; }
        public List<ExprStmtToken> getArguments() { return arguments; }
        public List<String> getArgumentNames() { return argumentNames; }
    }

    private List<Item> items = Collections.emptyList();

    public AttributeStmtToken(TokenMeta meta) {
        super(meta, TokenType.T_ATTRIBUTE);
    }

    public List<Item> getItems() { return items; }

    public void setItems(List<Item> items) {
        this.items = Collections.unmodifiableList(new ArrayList<Item>(items));
    }
}
