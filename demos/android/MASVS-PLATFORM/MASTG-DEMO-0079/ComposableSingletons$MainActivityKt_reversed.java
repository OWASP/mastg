package org.owasp.mastestapp.mastgdemo0079;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.PaddingKt;
import androidx.compose.foundation.style.StylePropertiesKt;
import androidx.compose.foundation.text.input.TextFieldStateKt;
import androidx.compose.foundation.text.input.TextObfuscationMode;
import androidx.compose.material3.SecureTextFieldKt;
import androidx.compose.material3.TextFieldKt;
import androidx.compose.material3.TextFieldLabelScope;
import androidx.compose.material3.TextKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.Updater;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.unit.Dp;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MainActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
@Metadata(k = 3, mv = {2, 4, 0}, xi = 48)
public final class ComposableSingletons$MainActivityKt {
    public static final ComposableSingletons$MainActivityKt INSTANCE = new ComposableSingletons$MainActivityKt();
    private static Function2<Composer, Integer, Unit> lambda$1863042791 = ComposableLambdaKt.composableLambdaInstance(1863042791, false, new Function2() { // from class: org.owasp.mastestapp.mastgdemo0079.ComposableSingletons$MainActivityKt$$ExternalSyntheticLambda0
        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(Object obj, Object obj2) {
            return ComposableSingletons$MainActivityKt.lambda_1863042791$lambda$0((Composer) obj, ((Integer) obj2).intValue());
        }
    });

    /* JADX INFO: renamed from: lambda$-1319428164, reason: not valid java name */
    private static Function3<TextFieldLabelScope, Composer, Integer, Unit> f53lambda$1319428164 = ComposableLambdaKt.composableLambdaInstance(-1319428164, false, new Function3() { // from class: org.owasp.mastestapp.mastgdemo0079.ComposableSingletons$MainActivityKt$$ExternalSyntheticLambda1
        @Override // kotlin.jvm.functions.Function3
        public final Object invoke(Object obj, Object obj2, Object obj3) {
            return ComposableSingletons$MainActivityKt.lambda__1319428164$lambda$0((TextFieldLabelScope) obj, (Composer) obj2, ((Integer) obj3).intValue());
        }
    });
    private static Function3<TextFieldLabelScope, Composer, Integer, Unit> lambda$779791506 = ComposableLambdaKt.composableLambdaInstance(779791506, false, new Function3() { // from class: org.owasp.mastestapp.mastgdemo0079.ComposableSingletons$MainActivityKt$$ExternalSyntheticLambda2
        @Override // kotlin.jvm.functions.Function3
        public final Object invoke(Object obj, Object obj2, Object obj3) {
            return ComposableSingletons$MainActivityKt.lambda_779791506$lambda$0((TextFieldLabelScope) obj, (Composer) obj2, ((Integer) obj3).intValue());
        }
    });

    /* JADX INFO: renamed from: lambda$-1506819857, reason: not valid java name */
    private static Function2<Composer, Integer, Unit> f54lambda$1506819857 = ComposableLambdaKt.composableLambdaInstance(-1506819857, false, new Function2() { // from class: org.owasp.mastestapp.mastgdemo0079.ComposableSingletons$MainActivityKt$$ExternalSyntheticLambda3
        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(Object obj, Object obj2) {
            return ComposableSingletons$MainActivityKt.lambda__1506819857$lambda$0((Composer) obj, ((Integer) obj2).intValue());
        }
    });

    /* JADX INFO: renamed from: getLambda$-1319428164$app, reason: not valid java name */
    public final Function3<TextFieldLabelScope, Composer, Integer, Unit> m10577getLambda$1319428164$app() {
        return f53lambda$1319428164;
    }

    /* JADX INFO: renamed from: getLambda$-1506819857$app, reason: not valid java name */
    public final Function2<Composer, Integer, Unit> m10578getLambda$1506819857$app() {
        return f54lambda$1506819857;
    }

    public final Function2<Composer, Integer, Unit> getLambda$1863042791$app() {
        return lambda$1863042791;
    }

    public final Function3<TextFieldLabelScope, Composer, Integer, Unit> getLambda$779791506$app() {
        return lambda$779791506;
    }

    static final Unit lambda_1863042791$lambda$0(Composer $composer, int $changed) {
        ComposerKt.sourceInformation($composer, "C26@1032L12:MainActivity.kt#t06a1x");
        if (!$composer.shouldExecute(($changed & 3) != 2, $changed & 1)) {
            $composer.skipToGroupEnd();
        } else {
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventStart(1863042791, $changed, -1, "org.owasp.mastestapp.mastgdemo0079.ComposableSingletons$MainActivityKt.lambda$1863042791.<anonymous> (MainActivity.kt:26)");
            }
            MainActivityKt.MainScreen($composer, 0);
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventEnd();
            }
        }
        return Unit.INSTANCE;
    }

    static final Unit lambda__1506819857$lambda$0(Composer $composer, int $changed) {
        Function0<ComposeUiNode> function0;
        ComposerKt.sourceInformation($composer, "C35@1129L519:MainActivity.kt#t06a1x");
        if (!$composer.shouldExecute(($changed & 3) != 2, $changed & 1)) {
            $composer.skipToGroupEnd();
        } else {
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventStart(-1506819857, $changed, -1, "org.owasp.mastestapp.mastgdemo0079.ComposableSingletons$MainActivityKt.lambda$-1506819857.<anonymous> (MainActivity.kt:35)");
            }
            Modifier modifierM1091paddingVpY3zN4$default = PaddingKt.m1091paddingVpY3zN4$default(Modifier.INSTANCE, 0.0f, Dp.m8397constructorimpl(16), 1, null);
            ComposerKt.sourceInformationMarkerStart($composer, 1341605231, "CC(Column)N(modifier,verticalArrangement,horizontalAlignment,content)87@4443L61,88@4509L134:Column.kt#2w3rfo");
            MeasurePolicy measurePolicyColumnMeasurePolicy = ColumnKt.columnMeasurePolicy(Arrangement.INSTANCE.getTop(), Alignment.INSTANCE.getStart(), $composer, ((6 >> 3) & 14) | ((6 >> 3) & StylePropertiesKt.TextDirectionMask));
            int i = (6 << 3) & StylePropertiesKt.TextDirectionMask;
            ComposerKt.sourceInformationMarkerStart($composer, -1159599143, "CC(Layout)N(content,modifier,measurePolicy)81@3355L27,84@3521L415:Layout.kt#80mrfh");
            int iHashCode = Long.hashCode(ComposablesKt.getCurrentCompositeKeyHashCode($composer, 0));
            CompositionLocalMap currentCompositionLocalMap = $composer.getCurrentCompositionLocalMap();
            Modifier modifierMaterializeModifier = ComposedModifierKt.materializeModifier($composer, modifierM1091paddingVpY3zN4$default);
            Function0<ComposeUiNode> constructor = ComposeUiNode.INSTANCE.getConstructor();
            int i2 = ((i << 6) & 896) | 6;
            ComposerKt.sourceInformationMarkerStart($composer, -553112988, "CC(ReusableComposeNode)N(factory,update,content)410@16216L9:Composables.kt#9igjgp");
            if (!($composer.getApplier() instanceof Applier)) {
                ComposablesKt.invalidApplier();
            }
            $composer.startReusableNode();
            if ($composer.getInserting()) {
                function0 = constructor;
                $composer.createNode(function0);
            } else {
                function0 = constructor;
                $composer.useNode();
            }
            Composer composerM4601constructorimpl = Updater.m4601constructorimpl($composer);
            Updater.m4609setimpl(composerM4601constructorimpl, measurePolicyColumnMeasurePolicy, ComposeUiNode.INSTANCE.getSetMeasurePolicy());
            Updater.m4609setimpl(composerM4601constructorimpl, currentCompositionLocalMap, ComposeUiNode.INSTANCE.getSetResolvedCompositionLocals());
            Updater.m4609setimpl(composerM4601constructorimpl, Integer.valueOf(iHashCode), ComposeUiNode.INSTANCE.getSetCompositeKeyHash());
            Updater.m4607reconcileimpl(composerM4601constructorimpl, ComposeUiNode.INSTANCE.getApplyOnDeactivatedNodeAssertion());
            Updater.m4609setimpl(composerM4601constructorimpl, modifierMaterializeModifier, ComposeUiNode.INSTANCE.getSetModifier());
            int i3 = (i2 >> 6) & 14;
            ComposerKt.sourceInformationMarkerStart($composer, 2093002350, "C89@4557L9:Column.kt#2w3rfo");
            ColumnScopeInstance columnScopeInstance = ColumnScopeInstance.INSTANCE;
            int i4 = ((6 >> 6) & StylePropertiesKt.TextDirectionMask) | 6;
            ComposerKt.sourceInformationMarkerStart($composer, 655757649, "C37@1232L24,36@1197L170,42@1421L24,41@1380L258:MainActivity.kt#t06a1x");
            TextFieldKt.TextField(TextFieldStateKt.m1832rememberTextFieldStateLepunE(null, 0L, $composer, 0, 3), PaddingKt.m1089padding3ABfNKs(Modifier.INSTANCE, Dp.m8397constructorimpl(4)), false, false, null, null, f53lambda$1319428164, null, null, null, null, null, null, false, null, null, null, null, null, null, null, null, null, null, null, $composer, 1572912, 0, 0, 33554364);
            SecureTextFieldKt.m3052SecureTextFieldXvU6IwQ(TextFieldStateKt.m1832rememberTextFieldStateLepunE(null, 0L, $composer, 0, 3), PaddingKt.m1089padding3ABfNKs(Modifier.INSTANCE, Dp.m8397constructorimpl(4)), false, null, null, lambda$779791506, null, null, null, null, null, null, false, null, TextObfuscationMode.INSTANCE.m1852getVisiblevTwcZD0(), (char) 0, null, null, null, null, null, null, null, $composer, 196656, 0, 0, 8372188);
            ComposerKt.sourceInformationMarkerEnd($composer);
            ComposerKt.sourceInformationMarkerEnd($composer);
            $composer.endNode();
            ComposerKt.sourceInformationMarkerEnd($composer);
            ComposerKt.sourceInformationMarkerEnd($composer);
            ComposerKt.sourceInformationMarkerEnd($composer);
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventEnd();
            }
        }
        return Unit.INSTANCE;
    }

    static final Unit lambda__1319428164$lambda$0(TextFieldLabelScope TextField, Composer $composer, int $changed) {
        Intrinsics.checkNotNullParameter(TextField, "$this$TextField");
        ComposerKt.sourceInformation($composer, "C38@1284L16:MainActivity.kt#t06a1x");
        if ($composer.shouldExecute(($changed & 17) != 16, $changed & 1)) {
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventStart(-1319428164, $changed, -1, "org.owasp.mastestapp.mastgdemo0079.ComposableSingletons$MainActivityKt.lambda$-1319428164.<anonymous> (MainActivity.kt:38)");
            }
            TextKt.m3325TextNvy7gAk("Username", null, 0L, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, null, $composer, 6, 0, 262142);
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventEnd();
            }
        } else {
            $composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final Unit lambda_779791506$lambda$0(TextFieldLabelScope SecureTextField, Composer $composer, int $changed) {
        Intrinsics.checkNotNullParameter(SecureTextField, "$this$SecureTextField");
        ComposerKt.sourceInformation($composer, "C45@1591L30:MainActivity.kt#t06a1x");
        if ($composer.shouldExecute(($changed & 17) != 16, $changed & 1)) {
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventStart(779791506, $changed, -1, "org.owasp.mastestapp.mastgdemo0079.ComposableSingletons$MainActivityKt.lambda$779791506.<anonymous> (MainActivity.kt:45)");
            }
            TextKt.m3325TextNvy7gAk("Visible Password Field", null, 0L, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, null, $composer, 6, 0, 262142);
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventEnd();
            }
        } else {
            $composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
