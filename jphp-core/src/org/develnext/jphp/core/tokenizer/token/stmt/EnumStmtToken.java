package org.develnext.jphp.core.tokenizer.token.stmt;

import org.develnext.jphp.core.tokenizer.TokenMeta;
import org.develnext.jphp.core.tokenizer.TokenType;
import php.runtime.reflection.ClassEntity;

/** Contextual PHP enum declaration token. */
public class EnumStmtToken extends ClassStmtToken {
    public EnumStmtToken(TokenMeta meta) {
        super(meta, TokenType.T_J_CUSTOM);
        setClassType(ClassEntity.Type.ENUM);
        setFinal(true);
    }
}
