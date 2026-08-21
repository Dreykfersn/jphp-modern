package org.develnext.jphp.core.tokenizer.token.stmt;

import org.develnext.jphp.core.tokenizer.TokenMeta;
import org.develnext.jphp.core.tokenizer.TokenType;
import org.develnext.jphp.core.tokenizer.token.expr.value.NameToken;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Parser-only representation; runtime enum metadata never references tokens. */
public class EnumCaseStmtToken extends StmtToken implements AttributeAware {
    private NameToken name;
    private ExprStmtToken value;
    private List<AttributeStmtToken> attributes = Collections.emptyList();

    public EnumCaseStmtToken(TokenMeta meta) {
        super(meta, TokenType.T_CASE);
    }

    public NameToken getName() { return name; }
    public void setName(NameToken name) { this.name = name; }
    public ExprStmtToken getValue() { return value; }
    public void setValue(ExprStmtToken value) { this.value = value; }

    @Override
    public List<AttributeStmtToken> getAttributes() { return attributes; }

    @Override
    public void setAttributes(List<AttributeStmtToken> attributes) {
        this.attributes = attributes == null ? Collections.<AttributeStmtToken>emptyList()
                : new ArrayList<AttributeStmtToken>(attributes);
    }
}
