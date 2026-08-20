package org.develnext.jphp.core.tokenizer.token.expr.value;

import org.develnext.jphp.core.tokenizer.TokenType;
import org.develnext.jphp.core.tokenizer.token.Token;
import org.develnext.jphp.core.tokenizer.TokenMeta;
import org.develnext.jphp.core.tokenizer.token.expr.ExprToken;
import org.develnext.jphp.core.tokenizer.token.expr.ValueExprToken;
import org.develnext.jphp.core.tokenizer.token.stmt.ExprStmtToken;

import java.util.List;
import java.util.ArrayList;

public class CallExprToken extends ValueExprToken implements CallableExprToken {
    private ExprToken name;
    private List<ExprStmtToken> parameters;
    private List<String> parameterNames;
    private boolean firstClassCallable;

    protected CallExprToken(TokenMeta meta, TokenType type) {
        super(meta, type);
    }

    public CallExprToken(TokenMeta meta) {
        super(meta, TokenType.T_J_CUSTOM);
    }

    public List<ExprStmtToken> getParameters() {
        return parameters;
    }

    public void setParameters(List<ExprStmtToken> parameters) {
        this.parameters = parameters;
    }

    public List<String> getParameterNames() {
        if (parameterNames == null) {
            parameterNames = new ArrayList<String>();
            for (int i = 0; parameters != null && i < parameters.size(); i++) {
                parameterNames.add(null);
            }
        }
        return parameterNames;
    }

    public void setParameterNames(List<String> parameterNames) {
        this.parameterNames = parameterNames;
    }

    public String getParameterName(int index) {
        return parameterNames == null || index >= parameterNames.size() ? null : parameterNames.get(index);
    }

    public boolean hasNamedParameters() {
        if (parameterNames != null) {
            for (String name : parameterNames) {
                if (name != null) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isFirstClassCallable() {
        return firstClassCallable;
    }

    public void setFirstClassCallable(boolean firstClassCallable) {
        this.firstClassCallable = firstClassCallable;
    }

    public void setName(ExprToken name) {
        this.name = name;
    }

    public Token getName() {
        return name;
    }
}
