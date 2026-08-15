package org.develnext.jphp.core.tokenizer.token.expr.operator;

import org.develnext.jphp.core.tokenizer.TokenMeta;
import org.develnext.jphp.core.tokenizer.TokenType;
import org.develnext.jphp.core.tokenizer.token.expr.OperatorExprToken;

/** PHP 8.5 pipe operator: pass the left value to the right callable. */
public class PipeExprToken extends OperatorExprToken {
    public PipeExprToken(TokenMeta meta) {
        super(meta, TokenType.T_PIPE);
    }

    @Override
    public int getPriority() {
        // PHP binds pipe after arithmetic, but before comparisons.
        return 65;
    }

    @Override
    public boolean isSide() {
        return false;
    }
}
