package org.develnext.jphp.core.compiler.jvm.statement.expr.value;

import org.develnext.jphp.core.compiler.jvm.misc.LocalVariable;
import org.develnext.jphp.core.compiler.jvm.statement.ExpressionStmtCompiler;
import org.develnext.jphp.core.compiler.jvm.statement.expr.BaseExprCompiler;
import org.develnext.jphp.core.tokenizer.token.expr.value.MatchExprToken;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LineNumberNode;
import php.runtime.Memory;
import php.runtime.env.Environment;
import php.runtime.env.TraceInfo;
import php.runtime.invoke.MatchHelper;

import java.util.List;

import static org.objectweb.asm.Opcodes.GOTO;
import static org.objectweb.asm.Opcodes.IFNE;

/** Lowers match to strict identity branches while evaluating only the selected result arm. */
public class MatchValueCompiler extends BaseExprCompiler<MatchExprToken> {
    public MatchValueCompiler(ExpressionStmtCompiler exprCompiler) {
        super(exprCompiler);
    }

    @Override
    public void write(MatchExprToken token, boolean returnValue) {
        LabelNode begin = new LabelNode();
        LabelNode end = new LabelNode();
        add(begin);

        int statementIndex = method.nextStatementIndex(MatchExprToken.class);
        LocalVariable subject = method.addLocalVariable("~matchSubject~" + statementIndex, begin, Memory.class);
        LocalVariable result = method.addLocalVariable("~matchResult~" + statementIndex, begin, Memory.class);
        subject.setEndLabel(end);
        result.setEndLabel(end);

        expr.writeExpression(token.getSubject(), true, false);
        expr.writePopBoxing();
        expr.writeVarStore(subject, false, true);

        List<MatchExprToken.Arm> arms = token.getArms();
        LabelNode[] armLabels = new LabelNode[arms.size()];
        LabelNode defaultLabel = null;
        for (int i = 0; i < arms.size(); i++) {
            armLabels[i] = new LabelNode();
            if (arms.get(i).isDefaultArm()) {
                defaultLabel = armLabels[i];
            }
        }
        LabelNode unmatched = new LabelNode();

        for (int i = 0; i < arms.size(); i++) {
            MatchExprToken.Arm arm = arms.get(i);
            if (arm.isDefaultArm()) {
                continue;
            }
            for (org.develnext.jphp.core.tokenizer.token.stmt.ExprStmtToken condition : arm.getConditions()) {
                expr.writeVarLoad(subject);
                expr.writeExpression(condition, true, false);
                expr.writePopBoxing();
                expr.writeSysDynamicCall(Memory.class, "identical", Boolean.TYPE, Memory.class);
                add(new JumpInsnNode(IFNE, armLabels[i]));
                expr.stackPop();
            }
        }
        add(new JumpInsnNode(GOTO, defaultLabel == null ? unmatched : defaultLabel));

        for (int i = 0; i < arms.size(); i++) {
            add(armLabels[i]);
            expr.writeExpression(arms.get(i).getValue(), true, false);
            expr.writePopBoxing();
            expr.writeVarStore(result, false, true);
            add(new JumpInsnNode(GOTO, end));
        }

        add(unmatched);
        expr.writePushEnv();
        expr.writePushTraceInfo(token);
        expr.writeVarLoad(subject);
        expr.writeSysStaticCall(
                MatchHelper.class,
                "unhandled",
                Memory.class,
                Environment.class,
                TraceInfo.class,
                Memory.class
        );
        expr.writeVarStore(result, false, true);

        add(end);
        add(new LineNumberNode(token.getMeta().getEndLine(), end));
        expr.writeVarLoad(result);
        if (!returnValue) {
            expr.writePopAll(1);
        }
        method.prevStatementIndex(MatchExprToken.class);
    }
}
