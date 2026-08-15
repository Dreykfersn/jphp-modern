package org.develnext.jphp.core.tokenizer.token.stmt;

import php.runtime.common.HintType;
import org.develnext.jphp.core.tokenizer.TokenMeta;
import org.develnext.jphp.core.tokenizer.TokenType;
import org.develnext.jphp.core.tokenizer.token.expr.value.NameToken;
import org.develnext.jphp.core.tokenizer.token.expr.value.VariableExprToken;
import php.runtime.reflection.support.TypeDescriptor;

public class ArgumentStmtToken extends StmtToken {
    private boolean reference;
    private boolean variadic;
    private HintType hintType;
    private NameToken hintTypeClass;
    private TypeDescriptor typeDescriptor;
    private VariableExprToken name;
    private ExprStmtToken value;
    private boolean optional;

    public ArgumentStmtToken(TokenMeta meta) {
        super(meta, TokenType.T_J_CUSTOM);
    }

    public NameToken getHintTypeClass() {
        return hintTypeClass;
    }

    public HintType getHintType() {
        return hintType;
    }

    public void setHintType(HintType hintType) {
        this.hintType = hintType;
        if (hintType != null && hintType != HintType.ANY) {
            this.typeDescriptor = TypeDescriptor.builtin(hintType);
        }
    }

    public void setHintTypeClass(NameToken typeHint) {
        this.hintTypeClass = typeHint;
        if (typeHint != null) {
            this.typeDescriptor = TypeDescriptor.className(typeHint.getName());
        }
    }

    public TypeDescriptor getTypeDescriptor() {
        return typeDescriptor;
    }

    public void setTypeDescriptor(TypeDescriptor typeDescriptor) {
        this.typeDescriptor = typeDescriptor;
        this.hintType = null;
        this.hintTypeClass = null;
        TypeDescriptor legacy = typeDescriptor;
        if (legacy != null && legacy.getKind() == TypeDescriptor.Kind.NULLABLE) {
            legacy = legacy.getNestedType();
        }
        if (legacy != null && legacy.getKind() == TypeDescriptor.Kind.BUILTIN) {
            this.hintType = legacy.getBuiltinType();
        }
    }

    public VariableExprToken getName() {
        return name;
    }

    public void setName(VariableExprToken name) {
        this.name = name;
    }

    public ExprStmtToken getValue() {
        return value;
    }

    public void setValue(ExprStmtToken value) {
        this.value = value;
    }

    public boolean isReference() {
        return reference;
    }

    public void setReference(boolean reference) {
        this.reference = reference;
    }

    public boolean isVariadic() {
        return variadic;
    }

    public void setVariadic(boolean variadic) {
        this.variadic = variadic;
    }

    public boolean isOptional() {
        return optional;
    }

    public void setOptional(boolean optional) {
        this.optional = optional;
    }
}
