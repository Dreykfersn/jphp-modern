package org.develnext.jphp.core.tokenizer.token.stmt;

import java.util.List;

public interface AttributeAware {
    List<AttributeStmtToken> getAttributes();
    void setAttributes(List<AttributeStmtToken> attributes);
}
