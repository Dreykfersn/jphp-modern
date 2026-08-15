package org.develnext.jphp.core.tokenizer.token.expr.value;

import org.develnext.jphp.core.tokenizer.TokenMeta;
import org.develnext.jphp.core.tokenizer.TokenType;
import org.develnext.jphp.core.tokenizer.token.expr.ValueExprToken;
import org.develnext.jphp.core.tokenizer.token.stmt.ExprStmtToken;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Structural AST node for a PHP 8 match expression. */
public class MatchExprToken extends ValueExprToken implements CallableExprToken {
    public static final class Arm {
        private final List<ExprStmtToken> conditions;
        private final ExprStmtToken value;
        private final boolean defaultArm;

        public Arm(List<ExprStmtToken> conditions, ExprStmtToken value, boolean defaultArm) {
            this.conditions = Collections.unmodifiableList(new ArrayList<ExprStmtToken>(conditions));
            this.value = value;
            this.defaultArm = defaultArm;
        }

        public List<ExprStmtToken> getConditions() {
            return conditions;
        }

        public ExprStmtToken getValue() {
            return value;
        }

        public boolean isDefaultArm() {
            return defaultArm;
        }
    }

    private ExprStmtToken subject;
    private List<Arm> arms = Collections.emptyList();

    public MatchExprToken(TokenMeta meta) {
        super(meta, TokenType.T_J_MATCH);
    }

    public ExprStmtToken getSubject() {
        return subject;
    }

    public void setSubject(ExprStmtToken subject) {
        this.subject = subject;
    }

    public List<Arm> getArms() {
        return arms;
    }

    public void setArms(List<Arm> arms) {
        this.arms = Collections.unmodifiableList(new ArrayList<Arm>(arms));
    }

    @Override
    public boolean isNamedToken() {
        return true;
    }
}
