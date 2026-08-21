package org.develnext.jphp.core.syntax.generators;

import org.develnext.jphp.core.syntax.SyntaxAnalyzer;
import org.develnext.jphp.core.syntax.generators.manually.SimpleExprGenerator;
import org.develnext.jphp.core.tokenizer.TokenType;
import org.develnext.jphp.core.tokenizer.token.CommentToken;
import org.develnext.jphp.core.tokenizer.token.ColonToken;
import org.develnext.jphp.core.tokenizer.token.SemicolonToken;
import org.develnext.jphp.core.tokenizer.token.Token;
import org.develnext.jphp.core.tokenizer.token.expr.BraceExprToken;
import org.develnext.jphp.core.tokenizer.token.expr.CommaToken;
import org.develnext.jphp.core.tokenizer.token.expr.operator.AssignExprToken;
import org.develnext.jphp.core.tokenizer.token.expr.value.*;
import org.develnext.jphp.core.tokenizer.token.stmt.*;
import php.runtime.common.LangMode;
import php.runtime.common.Messages;
import php.runtime.common.Modifier;
import org.develnext.jphp.core.common.Separator;
import php.runtime.common.StringUtils;
import php.runtime.env.Package;
import php.runtime.exceptions.ParseException;
import php.runtime.exceptions.support.ErrorType;
import php.runtime.reflection.ClassEntity;
import php.runtime.reflection.support.TypeDescriptor;

import java.util.*;

public class ClassGenerator extends Generator<ClassStmtToken> {

    @SuppressWarnings("unchecked")
    private final static Class<? extends Token>[] modifiers = new Class[]{
        PrivateStmtToken.class,
        ProtectedStmtToken.class,
        PublicStmtToken.class,
        StaticExprToken.class,
        FinalStmtToken.class,
        AbstractStmtToken.class,
        ReadonlyStmtToken.class,
        VarStmtToken.class,
        ConstStmtToken.class
    };

    @SuppressWarnings("unchecked")
    private final static Class<? extends Token>[] constModifiers = new Class[]{
        PrivateStmtToken.class,
        ProtectedStmtToken.class,
        PublicStmtToken.class,
    };

    public ClassGenerator(SyntaxAnalyzer analyzer) {
        super(analyzer);
    }

    protected void processName(ClassStmtToken result, ListIterator<Token> iterator){
        Token name = nextTokenSensitive(iterator);
        if (name instanceof NameToken){
            result.setName((NameToken)name);
            if (name instanceof ParentExprToken)
                unexpectedToken(name);
        } else
            unexpectedToken(name, TokenType.T_STRING);
    }

    protected void _processImplements(Token token, ClassStmtToken result, ListIterator<Token> iterator){
        ImplementsStmtToken implement = new ImplementsStmtToken(token.getMeta());

        Token prev = null;
        List<FulledNameToken> names = new ArrayList<FulledNameToken>();
        do {
            token = nextToken(iterator);
            if (token instanceof NameToken){
                names.add(analyzer.getRealName((NameToken)token));
            } else if (token instanceof CommaToken){
                if (!(prev instanceof NameToken))
                    unexpectedToken(token);
            } else if (isOpenedBrace(token, BraceExprToken.Kind.BLOCK)){
                iterator.previous();
                break;
            } else
                unexpectedToken(token);

            prev = token;
        } while (true);

        implement.setNames(names);
        result.setImplement(implement);
    }

    protected void processExtends(ClassStmtToken result, ListIterator<Token> iterator){
        Token token = nextToken(iterator);
        if (token instanceof ExtendsStmtToken){
            if (result.isTrait())
                unexpectedToken(token);

            if (result.isInterface()){
                _processImplements(token, result, iterator);
            } else {
                ExtendsStmtToken extend = (ExtendsStmtToken)token;
                FulledNameToken what = analyzer.generator(NameGenerator.class).getToken(nextToken(iterator), iterator);

                if (what == null) {
                    unexpectedToken(extend);
                }

                extend.setName(analyzer.getRealName(what));
                result.setExtend(extend);
            }
        } else
            iterator.previous();
    }

    protected void processImplements(ClassStmtToken result, ListIterator<Token> iterator){
        checkUnexpectedEnd(iterator);
        Token token = iterator.next();
        if (token instanceof ImplementsStmtToken){
            if (result.isTrait())
                unexpectedToken(token);

            if (result.isInterface())
                unexpectedToken(token, "extends");

            _processImplements(token, result, iterator);
            /*
            ImplementsStmtToken implement = new ImplementsStmtToken(token.getMeta());

            Token prev = null;
            List<FulledNameToken> names = new ArrayList<FulledNameToken>();
            do {
                token = nextToken(iterator);
                if (token instanceof NameToken){
                    names.add(analyzer.getRealName((NameToken)token));
                } else if (token instanceof CommaToken){
                    if (!(prev instanceof NameToken))
                        unexpectedToken(token);
                } else if (isOpenedBrace(token, BraceExprToken.Kind.BLOCK)){
                    iterator.previous();
                    break;
                } else
                    unexpectedToken(token);

                prev = token;
            } while (true);

            implement.setNames(names);
            result.setImplement(implement);*/
        } else
            iterator.previous();
    }

    protected List<ClassVarStmtToken> processProperty(ClassStmtToken clazz, VariableExprToken current,
                                                      List<Token> modifiers,
                                                      ListIterator<Token> iterator,
                                                      TypeDescriptor typeDescriptor){
        Token next = current;
        Token prev = null;
        Set<VariableExprToken> variables = new LinkedHashSet<VariableExprToken>();
        List<ExprStmtToken> initValues = new ArrayList<>();

        ExprStmtToken initValue = null;

        List<ClassVarStmtToken> result = new ArrayList<ClassVarStmtToken>();

        Modifier modifier = Modifier.PUBLIC;
        boolean isStatic = false;
        boolean readOnly = clazz.isReadOnly();
        for(Token token : modifiers){
            if (token instanceof PrivateStmtToken)
                modifier = Modifier.PRIVATE;
            else if (token instanceof ProtectedStmtToken)
                modifier = Modifier.PROTECTED;
            else if (token instanceof StaticExprToken)
                isStatic = true;
            else if (token instanceof ReadonlyStmtToken)
                readOnly = true;
        }

        if (readOnly && typeDescriptor == null) {
            analyzer.getEnvironment().error(
                    current.toTraceInfo(analyzer.getContext()), ErrorType.E_COMPILE_ERROR,
                    "Readonly property %s::$%s must have type", clazz.getFulledName(), current.getName()
            );
        }
        if (readOnly && isStatic) {
            analyzer.getEnvironment().error(
                    current.toTraceInfo(analyzer.getContext()), ErrorType.E_COMPILE_ERROR,
                    "Static property %s::$%s cannot be readonly", clazz.getFulledName(), current.getName()
            );
        }

        do {
            if (next instanceof VariableExprToken){
                if (!variables.add((VariableExprToken)next)) {
                    throw new ParseException(
                            Messages.ERR_IDENTIFIER_X_ALREADY_USED.fetch(next.getWord()),
                            next.toTraceInfo(analyzer.getContext())
                    );
                }
                initValues.add(null);
            } else if (next instanceof CommaToken){
                if (!(prev instanceof VariableExprToken))
                    unexpectedToken(next);
            } else if (next instanceof AssignExprToken){
                if (!(prev instanceof VariableExprToken))
                    unexpectedToken(next);

                initValue = analyzer.generator(SimpleExprGenerator.class)
                        .getToken(nextToken(iterator), iterator, Separator.COMMA_OR_SEMICOLON, null);
                initValues.set(initValues.size() - 1, initValue);

                if (iterator.hasPrevious() && isBreak(iterator.previous())) {
                    iterator.next();
                    break;
                }

                if (iterator.hasNext()) {
                    iterator.next();
                }
                //break;
            } else if (next instanceof SemicolonToken){
                if (!(prev instanceof VariableExprToken))
                    unexpectedToken(next);
                break;
            }

            prev = next;
            next = nextToken(iterator);
        } while (true);

        int i = 0;

        for(VariableExprToken variable : variables){
            ClassVarStmtToken classVar = new ClassVarStmtToken(variable.getMeta());
            classVar.setModifier(modifier);
            classVar.setStatic(isStatic);
            classVar.setValue(initValues.get(i));
            classVar.setVariable(variable);
            classVar.setClazz(clazz);
            classVar.setTypeDescriptor(typeDescriptor);
            classVar.setReadOnly(readOnly);

            if (readOnly && classVar.getValue() != null) {
                analyzer.getEnvironment().error(
                        variable.toTraceInfo(analyzer.getContext()), ErrorType.E_COMPILE_ERROR,
                        "Readonly property %s::$%s cannot have default value", clazz.getFulledName(), variable.getName()
                );
            }

            result.add(classVar);
            i++;
        }

        return result;
    }

    protected boolean isPropertyTypeStart(Token token) {
        return token instanceof NameToken
                || token instanceof SelfExprToken
                || token instanceof NullExprToken
                || token instanceof org.develnext.jphp.core.tokenizer.token.expr.operator.ValueIfElseToken
                || isOpenedBrace(token, BraceExprToken.Kind.SIMPLE);
    }

    private boolean containsBuiltin(TypeDescriptor descriptor, php.runtime.common.HintType wanted) {
        if (descriptor == null) return false;
        if (descriptor.getKind() == TypeDescriptor.Kind.BUILTIN) {
            return descriptor.getBuiltinType() == wanted;
        }
        for (TypeDescriptor member : descriptor.getTypes()) {
            if (containsBuiltin(member, wanted)) return true;
        }
        return false;
    }

    private void addPromotedProperties(ClassStmtToken clazz, MethodStmtToken method,
                                       List<ClassVarStmtToken> properties) {
        for (ArgumentStmtToken argument : method.getArguments()) {
            if (!argument.isPromoted()) continue;

            if (!"__construct".equalsIgnoreCase(method.getName().getName())
                    || method.isStatic() || method.isAbstract() || clazz.isInterface()
                    || clazz.isTrait()) {
                unexpectedToken(argument, "constructor promoted property");
            }
            if (argument.isVariadic()) {
                unexpectedToken(argument, "non-variadic promoted property");
            }
            if (containsBuiltin(argument.getTypeDescriptor(), php.runtime.common.HintType.CALLABLE)
                    || containsBuiltin(argument.getTypeDescriptor(), php.runtime.common.HintType.VOID)) {
                unexpectedToken(argument, "valid property type");
            }

            String name = argument.getName().getName();
            for (ClassVarStmtToken existing : properties) {
                if (existing.getVariable().getName().equals(name)) {
                    analyzer.getEnvironment().error(
                            argument.toTraceInfo(analyzer.getContext()), ErrorType.E_COMPILE_ERROR,
                            "Cannot redeclare %s::$%s", clazz.getFulledName(), name
                    );
                }
            }

            ClassVarStmtToken property = new ClassVarStmtToken(argument.getMeta());
            property.setClazz(clazz);
            property.setVariable(argument.getName());
            property.setModifier(argument.getPromotedModifier());
            property.setTypeDescriptor(argument.getTypeDescriptor());
            property.setStatic(false);
            property.setValue(null);
            property.setPromoted(true);
            property.setReadOnly(clazz.isReadOnly() || argument.isPromotedReadOnly());
            property.setAttributes(argument.getAttributes());
            if (property.isReadOnly() && property.getTypeDescriptor() == null) {
                unexpectedToken(argument, "typed readonly promoted property");
            }
            properties.add(property);
        }
    }

    protected void processUse(ClassStmtToken result, ListIterator<Token> iterator) {
        if (result.isInterface())
            unexpectedToken(iterator.previous());

        Token prev = null;
        List<NameToken> uses = new ArrayList<NameToken>();
        do {
            Token token = nextToken(iterator);
            if (token instanceof NameToken){
                uses.add(analyzer.getRealName((NameToken)token));
            } else if (token instanceof CommaToken){
                if (!(prev instanceof NameToken))
                    unexpectedToken(token);
            } else if (token instanceof SemicolonToken) {
                break;
            } else if (isOpenedBrace(token, BraceExprToken.Kind.BLOCK)){
                processBlock(result, uses.get(0), iterator);
                break;
            } else
                unexpectedToken(token);

            prev = token;
        } while (true);

        result.getUses().addAll(uses);
    }

    protected void processBlock(ClassStmtToken result, NameToken firstTraitName, ListIterator<Token> iterator) {
        if (result.isInterface())
            unexpectedToken(iterator.previous());

        while (true) {
            NameToken className = nextAndExpectedSensitive(iterator, NameToken.class);
            NameToken methodName;

            Token token = nextToken(iterator);
            if (token instanceof StaticAccessExprToken) {
                className = analyzer.getRealName(className);

                Token nextTokenSensitive = nextTokenSensitive(iterator);

                if (nextTokenSensitive instanceof NameToken) {
                    methodName = (NameToken) nextTokenSensitive;
                } else {
                    unexpectedToken(nextTokenSensitive);
                    return;
                }
            } else {
                iterator.previous();
                methodName = className;
                if (className.getClass() != NameToken.class)
                    unexpectedToken(className);

                className = firstTraitName;
            }

            Token what = nextToken(iterator);
            if (what instanceof AsStmtToken) {
                Token one = nextTokenSensitive(iterator, PrivateStmtToken.class, ProtectedStmtToken.class, PublicStmtToken.class, FinalStmtToken.class, StaticExprToken.class);

                if (one instanceof NameToken) {
                    result.addAlias(
                            className.getName(),
                            methodName.getName(), null,
                            ((NameToken) one).getName()
                    );
                } else if (isTokenClass(one, PrivateStmtToken.class, ProtectedStmtToken.class, PublicStmtToken.class)) {
                    Modifier modifier = Modifier.PRIVATE;
                    if (one instanceof ProtectedStmtToken)
                        modifier = Modifier.PROTECTED;
                    else if (one instanceof PublicStmtToken)
                        modifier = Modifier.PUBLIC;

                    token = nextTokenSensitive(iterator);
                    String name = null;
                    if (token instanceof NameToken) {
                        NameToken two = (NameToken)token;
                        if (two.getClass() != NameToken.class)
                            unexpectedToken(two);

                        name = two.getName();
                    } else if (token instanceof SemicolonToken) {
                        iterator.previous();
                        // nop
                    } else
                        unexpectedToken(token);

                    result.addAlias(className.getName(), methodName.getName(), modifier, name);
                } else
                    unexpectedToken(one);

                nextAndExpected(iterator, SemicolonToken.class);
            } else if (what instanceof InsteadofStmtToken) {
                Set<String> names = new HashSet<String>();
                Set<String> namesLower = new HashSet<String>();
                NameToken cls;
                while (true) {
                    cls = nextAndExpected(iterator, NameToken.class);
                    cls = analyzer.getRealName(cls);

                    if (!namesLower.add(cls.getName().toLowerCase())) {
                        analyzer.getEnvironment().error(
                                iterator.previous().toTraceInfo(analyzer.getContext()),
                                ErrorType.E_ERROR,
                                Messages.ERR_TRAIT_MULTIPLE_RULE,
                                methodName.getName(),
                                cls.getName()
                        );
                    }

                    names.add(cls.getName());
                    Token next = nextToken(iterator);

                    if (next instanceof CommaToken) continue;
                    if (next instanceof SemicolonToken) break;
                }

                if (!result.addReplacement(className.getName(), methodName.getName(), names)){
                    analyzer.getEnvironment().error(
                            iterator.previous().toTraceInfo(analyzer.getContext()),
                            ErrorType.E_ERROR,
                            Messages.ERR_TRAIT_MULTIPLE_RULE,
                            methodName.getName(),
                            cls.getName()
                    );
                }
            } else
                unexpectedToken(what);

            if (isClosedBrace(nextTokenAndPrev(iterator), BraceExprToken.Kind.BLOCK)) {
                iterator.next();
                break;
            }
        }
    }

    @SuppressWarnings("unchecked")
    protected void processBody(ClassStmtToken result, ListIterator<Token> iterator){
        analyzer.setClazz(result);

        Token token = nextToken(iterator);
        if (token instanceof BraceExprToken){
            BraceExprToken brace = (BraceExprToken)token;
            if (brace.isBlockOpened()){

                List<ConstStmtToken> constants = new ArrayList<ConstStmtToken>();
                List<MethodStmtToken> methods = new ArrayList<MethodStmtToken>();
                List<ClassVarStmtToken> properties = new ArrayList<ClassVarStmtToken>();
                List<EnumCaseStmtToken> enumCases = new ArrayList<EnumCaseStmtToken>();

                List<Token> modifiers = new ArrayList<Token>();
                List<AttributeStmtToken> pendingAttributes = new ArrayList<AttributeStmtToken>();
                CommentToken lastComment = null;

                boolean breakByClose = false;

                while (iterator.hasNext()){
                    Token current = iterator.next();
                    if (current instanceof ExprStmtToken)
                        unexpectedToken(current, "expression");

                    if (current instanceof AttributeStmtToken) {
                        pendingAttributes.add(analyzer.generator(AttributeGenerator.class).getToken(current, iterator));
                    } else if (current instanceof CaseStmtToken) {
                        if (!result.isEnum()) {
                            unexpectedToken(current);
                        }
                        if (!modifiers.isEmpty()) {
                            unexpectedToken(modifiers.get(0));
                        }

                        Token caseName = nextTokenSensitive(iterator);
                        if (!(caseName instanceof NameToken)) {
                            unexpectedToken(caseName, "enum case name");
                        }
                        EnumCaseStmtToken enumCase = new EnumCaseStmtToken(current.getMeta());
                        enumCase.setName((NameToken) caseName);
                        enumCase.setAttributes(pendingAttributes);
                        pendingAttributes.clear();

                        Token afterName = nextToken(iterator);
                        if (afterName instanceof AssignExprToken) {
                            ExprStmtToken value = analyzer.generator(SimpleExprGenerator.class)
                                    .getToken(nextToken(iterator), iterator, Separator.SEMICOLON, null);
                            if (value == null) unexpectedToken(iterator.previous(), "enum case value");
                            enumCase.setValue(value);
                        } else if (!(afterName instanceof SemicolonToken)) {
                            unexpectedToken(afterName, "; or =");
                        }
                        enumCases.add(enumCase);
                    } else if (current instanceof ConstStmtToken) {
                        if (result.isTrait()) {
                            unexpectedToken(current);
                        }

                        ConstStmtToken one = analyzer.generator(ConstGenerator.class).getToken(current, iterator);
                        one.setClazz(result);
                        one.setDocComment(lastComment);
                        one.setModifier(Modifier.PUBLIC);
                        one.setAttributes(pendingAttributes);
                        pendingAttributes.clear();

                        for (Token modifier : modifiers) {
                            if (modifier instanceof PrivateStmtToken) {
                                one.setModifier(Modifier.PRIVATE);
                            } else if (modifier instanceof ProtectedStmtToken) {
                                one.setModifier(Modifier.PROTECTED);
                            } else if (modifier instanceof PublicStmtToken) {
                                one.setModifier(Modifier.PUBLIC);
                            } else {
                                unexpectedToken(modifier);
                            }
                        }

                        lastComment = null;

                        constants.add(one);
                        modifiers.clear();
                    } else if (isTokenClass(current, ClassGenerator.modifiers)){
                        for(Token modifier : modifiers){
                            if (modifier.getType() == current.getType())
                                unexpectedToken(current);
                        }
                        modifiers.add(current);
                    } else if (current instanceof VariableExprToken) {
                        if (result.isEnum()) {
                            unexpectedToken(current, "enum case or method");
                        }
                        if (result.isInterface()) {
                            analyzer.getEnvironment().error(
                                    result.toTraceInfo(analyzer.getContext()),
                                    ErrorType.E_ERROR,
                                    Messages.ERR_INTERFACE_MAY_NOT_INCLUDE_VARS
                            );
                        }

                        for(Token modifier : modifiers){
                            if (isTokenClass(modifier, FinalStmtToken.class, AbstractStmtToken.class, ConstStmtToken.class)) {
                                unexpectedToken(modifier);
                            }
                        }

                        List<ClassVarStmtToken> vars = processProperty(
                                result, (VariableExprToken) current, modifiers, iterator, null
                        );

                        if (lastComment != null) {
                            for (ClassVarStmtToken var : vars) {
                                var.setDocComment(lastComment);
                            }

                            lastComment = null;
                        }

                        properties.addAll(vars);
                        for (ClassVarStmtToken var : vars) var.setAttributes(pendingAttributes);
                        pendingAttributes.clear();
                        modifiers.clear();
                    } else if (isPropertyTypeStart(current)) {
                        if (result.isEnum()) {
                            unexpectedToken(current, "enum case or method");
                        }
                        TypeHintGenerator.Result type = analyzer.generator(TypeHintGenerator.class)
                                .parse(current, iterator, TypeHintGenerator.Usage.PROPERTY);
                        if (!(type.getNext() instanceof VariableExprToken)) {
                            unexpectedToken(type.getNext(), "property variable");
                        }

                        List<ClassVarStmtToken> vars = processProperty(
                                result, (VariableExprToken) type.getNext(), modifiers, iterator, type.getDescriptor()
                        );

                        if (lastComment != null) {
                            for (ClassVarStmtToken var : vars) {
                                var.setDocComment(lastComment);
                            }
                            lastComment = null;
                        }

                        properties.addAll(vars);
                        for (ClassVarStmtToken var : vars) var.setAttributes(pendingAttributes);
                        pendingAttributes.clear();
                        modifiers.clear();
                    } else if (current instanceof FunctionStmtToken) {
                        FunctionStmtToken function = analyzer.generator(FunctionGenerator.class).getToken(current, iterator);

                        if (function == null) {
                            nextToken(iterator);
                            unexpectedToken(iterator);
                        }

                        MethodStmtToken method = new MethodStmtToken(function);
                        if (result.isEnum()) {
                            String enumMethod = method.getName().getName();
                            if ("__construct".equalsIgnoreCase(enumMethod)
                                    || "__clone".equalsIgnoreCase(enumMethod)
                                    || "cases".equalsIgnoreCase(enumMethod)
                                    || (result.getEnumBackingType() != null
                                        && ("from".equalsIgnoreCase(enumMethod)
                                            || "tryFrom".equalsIgnoreCase(enumMethod)))) {
                                unexpectedToken(method, "enum method");
                            }
                        }
                        method.setAttributes(pendingAttributes);
                        pendingAttributes.clear();
                        method.setClazz(result);
                        method.setDocComment(lastComment);

                        lastComment = null;

                        for (Token modifier : modifiers) {
                            if (modifier instanceof AbstractStmtToken)
                                method.setAbstract(true);
                            else if (modifier instanceof StaticExprToken)
                                method.setStatic(true);
                            else if (modifier instanceof FinalStmtToken) {
                                method.setFinal(true);
                            } else if (modifier instanceof PublicStmtToken) {
                                if (method.getModifier() != null)
                                    unexpectedToken(modifier);

                                method.setModifier(Modifier.PUBLIC);
                            } else if (modifier instanceof PrivateStmtToken) {
                                if (method.getModifier() != null)
                                    unexpectedToken(modifier);

                                method.setModifier(Modifier.PRIVATE);
                            } else if (modifier instanceof ProtectedStmtToken) {
                                if (method.getModifier() != null)
                                    unexpectedToken(modifier);

                                method.setModifier(Modifier.PROTECTED);
                            }
                        }
                        if (method.getModifier() == null)
                            method.setModifier(Modifier.PUBLIC);

                        addPromotedProperties(result, method, properties);
                        methods.add(method);
                        modifiers.clear();
                    } else if (current instanceof NamespaceUseStmtToken) {
                        if (!pendingAttributes.isEmpty()) {
                            unexpectedToken(pendingAttributes.get(pendingAttributes.size() - 1), "property or method attribute");
                        }

                        processUse(result, iterator);
                        lastComment = null;
                    } else if (isClosedBrace(current, BraceExprToken.Kind.BLOCK)) {
                        if (!pendingAttributes.isEmpty()) {
                            unexpectedToken(pendingAttributes.get(pendingAttributes.size() - 1), "property or method attribute");
                        }

                        breakByClose = true;
                        break;
                    } else if (current instanceof CommentToken){
                        lastComment = (CommentToken) current;
                    } else
                        unexpectedToken(current);
                }

                if (!breakByClose) { // bug-fix from DN.
                    token = nextTokenAndPrev(iterator);

                    if (!isClosedBrace(token, BraceExprToken.Kind.BLOCK)) {
                        unexpectedToken(token);
                    }
                } // ---

                result.setConstants(constants);

                result.setMethods(methods);
                result.setProperties(properties);
                result.setEnumCases(enumCases);
                analyzer.setClazz(null);
                return;
            }
        }

        unexpectedToken(token, "{");
    }

    @SuppressWarnings("unchecked")
    protected ClassStmtToken processDefine(Token current, ListIterator<Token> iterator){
        ClassStmtToken result = null;

        if (current instanceof ReadonlyStmtToken) {
            Token next = nextToken(iterator);
            if (!(next instanceof ClassStmtToken) || next instanceof EnumStmtToken) {
                unexpectedToken(next, "class");
            }
            result = (ClassStmtToken) next;
            result.setReadOnly(true);
        } else if (isTokenClass(current, FinalStmtToken.class, AbstractStmtToken.class)){
            Token next = nextToken(iterator);
            if (next instanceof ClassStmtToken){
                result = (ClassStmtToken)next;
                result.setInterface(false);

                result.setAbstract(current instanceof AbstractStmtToken);
                result.setFinal(current instanceof FinalStmtToken);

                //return result;
            } else if (next instanceof InterfaceStmtToken || next instanceof TraitStmtToken) {
                unexpectedToken(current);
            } else if (next instanceof AbstractStmtToken || next instanceof FinalStmtToken){
                unexpectedToken(next);
            } else {
                iterator.previous();
            }
        }

        if (current instanceof ClassStmtToken)
            result = (ClassStmtToken)current;
        else if (current instanceof InterfaceStmtToken){
            result = new ClassStmtToken(current.getMeta());
            result.setInterface(true);
        } else if (current instanceof TraitStmtToken) {
            result = new ClassStmtToken(current.getMeta());
            result.setClassType(ClassEntity.Type.TRAIT);
        }

        if (result != null) {
            iterator.previous();
            if ((result.isFinal() || result.isAbstract()) && !result.isEnum())
                iterator.previous();

            if (iterator.hasPrevious()) {
                Token tk = iterator.previous();
                if (tk instanceof CommentToken) {
                    result.setDocComment((CommentToken)tk);
                }
                iterator.next();
            }

            if ((result.isFinal() || result.isAbstract()) && !result.isEnum())
                iterator.next();

            iterator.next();
        }

        return result;
    }

    protected void processEnumBacking(ClassStmtToken result, ListIterator<Token> iterator) {
        Token token = nextToken(iterator);
        if (!(token instanceof ColonToken)) {
            iterator.previous();
            return;
        }

        Token backing = nextTokenSensitive(iterator);
        if (!(backing instanceof NameToken)) {
            unexpectedToken(backing, "int or string enum backing type");
        }
        String name = ((NameToken) backing).getName().toLowerCase();
        if ("int".equals(name)) {
            result.setEnumBackingType(php.runtime.common.HintType.INT);
        } else if ("string".equals(name)) {
            result.setEnumBackingType(php.runtime.common.HintType.STRING);
        } else {
            unexpectedToken(backing, "int or string enum backing type");
        }
    }

    @Override
    public ClassStmtToken getToken(Token current, ListIterator<Token> iterator) {
        ClassStmtToken result = processDefine(current, iterator);

        if (result != null) {
            if (analyzer.getClazz() != null)
                unexpectedToken(current);

            analyzer.setClazz(result);
            result.setNamespace(analyzer.getNamespace());

            processName(result, iterator);
            if (result.isEnum()) {
                processEnumBacking(result, iterator);
            } else {
                processExtends(result, iterator);
            }
            processImplements(result, iterator);
            processBody(result, iterator);
            analyzer.setClazz(null);
        }

        return result;
    }
}
