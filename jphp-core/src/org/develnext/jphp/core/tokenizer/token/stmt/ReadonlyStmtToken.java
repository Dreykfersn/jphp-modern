package org.develnext.jphp.core.tokenizer.token.stmt;

import org.develnext.jphp.core.tokenizer.TokenMeta;
import org.develnext.jphp.core.tokenizer.TokenType;

public class ReadonlyStmtToken extends StmtToken {
    public ReadonlyStmtToken(TokenMeta meta) {
        super(meta, TokenType.T_J_CUSTOM);
    }
}
