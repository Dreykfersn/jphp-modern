package org.develnext.jphp.core.tokenizer.token.expr.value;

import org.develnext.jphp.core.tokenizer.TokenMeta;
import org.develnext.jphp.core.tokenizer.TokenType;
import org.develnext.jphp.core.tokenizer.token.expr.ValueExprToken;
import org.develnext.jphp.core.tokenizer.token.stmt.ExprStmtToken;

public class ThrowExprToken extends ValueExprToken {
    private ExprStmtToken exception;

    public ThrowExprToken(TokenMeta meta) {
        super(meta, TokenType.T_THROW);
    }

    public ExprStmtToken getException() { return exception; }
    public void setException(ExprStmtToken exception) { this.exception = exception; }
}
