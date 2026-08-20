package org.develnext.jphp.core.tokenizer.token.expr.value;

import org.develnext.jphp.core.tokenizer.TokenMeta;
import org.develnext.jphp.core.tokenizer.TokenType;
import org.develnext.jphp.core.tokenizer.token.Token;
import org.develnext.jphp.core.tokenizer.token.expr.ValueExprToken;
import org.develnext.jphp.core.tokenizer.token.stmt.ExprStmtToken;

import java.util.List;
import java.util.ArrayList;

public class NewExprToken extends ValueExprToken implements CallableExprToken {
    private Token name;
    private ExprStmtToken exprName;
    private List<ExprStmtToken> parameters;
    private List<String> parameterNames;

    public NewExprToken(TokenMeta meta) {
        super(meta, TokenType.T_NEW);
    }

    public Token getName() {
        return name;
    }

    public void setName(FulledNameToken name) {
        this.name = name;
    }

    public void setName(SelfExprToken name) {
        this.name = name;
    }

    public void setName(ExprStmtToken name){
        this.exprName = name;
    }

    public void setName(StaticExprToken name){
        this.name = name;
    }

    public boolean isDynamic(){
        return exprName != null;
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

    public boolean hasNamedParameters() {
        for (String name : getParameterNames()) {
            if (name != null) return true;
        }
        return false;
    }

    @Override
    public boolean isNamedToken() {
        return true;
    }

    public ExprStmtToken getExprName() {
        return exprName;
    }
}
