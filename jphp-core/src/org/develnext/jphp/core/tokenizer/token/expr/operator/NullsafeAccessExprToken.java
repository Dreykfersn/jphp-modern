package org.develnext.jphp.core.tokenizer.token.expr.operator;

import org.develnext.jphp.core.tokenizer.TokenMeta;
import org.develnext.jphp.core.tokenizer.TokenType;

/** PHP 8 nullsafe object access ({@code ?->}). */
public class NullsafeAccessExprToken extends DynamicAccessExprToken {
    public NullsafeAccessExprToken(TokenMeta meta) {
        super(meta);
        setNullsafe(true);
    }

    @Override
    public TokenType getType() {
        return TokenType.T_NULLSAFE_OBJECT_OPERATOR;
    }
}
