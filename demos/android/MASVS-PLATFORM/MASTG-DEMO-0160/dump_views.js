// Dumps the view hierarchy of the foreground Activity with the effective
// isAccessibilityDataSensitive() value of each view shortly after MastgTest.mastgTest() runs.

const DUMP_DELAY_MS = 1500;
let pendingDump = null;

function describe(view) {
    const TextView = Java.use("android.widget.TextView");
    const EditText = Java.use("android.widget.EditText");
    let description = view.getClass().getName();

    const id = view.getId();
    if (id !== -1) {
        try {
            description += ` id=${view.getResources().getResourceEntryName(id)}`;
        } catch (e) {
            // Generated ID without a resource entry.
        }
    }

    if (TextView.class.isInstance(view)) {
        const textView = Java.cast(view, TextView);
        const hint = textView.getHint();
        if (hint !== null) {
            description += ` hint="${hint.toString()}"`;
        }
        if (!EditText.class.isInstance(view)) {
            const text = textView.getText();
            if (text !== null && text.length() > 0) {
                description += ` text="${text.toString()}"`;
            }
        }
    }
    return description;
}

function walk(view, depth, lines) {
    const ViewGroup = Java.use("android.view.ViewGroup");
    lines.push(
        `${"  ".repeat(depth)}${describe(view)}` +
        ` isAccessibilityDataSensitive=${view.isAccessibilityDataSensitive()}` +
        ` filterTouchesWhenObscured=${view.getFilterTouchesWhenObscured()}`
    );
    if (ViewGroup.class.isInstance(view)) {
        const group = Java.cast(view, ViewGroup);
        for (let i = 0; i < group.getChildCount(); i++) {
            walk(group.getChildAt(i), depth + 1, lines);
        }
    }
}

function dumpViews() {
    Java.perform(() => {
        Java.scheduleOnMainThread(() => {
            Java.choose("android.app.Activity", {
                onMatch(activity) {
                    if (activity.isFinishing() || activity.isDestroyed() || !activity.hasWindowFocus()) {
                        return;
                    }
                    const lines = [];
                    walk(activity.getWindow().getDecorView(), 0, lines);
                    console.log(`\n[*] View hierarchy of ${activity.getClass().getName()}:`);
                    console.log(lines.join("\n"));
                },
                onComplete() {
                    console.log("\n[*] Finished dumping the view hierarchy.");
                }
            });
        });
    });
}

Java.perform(() => {
    const View = Java.use("android.view.View");
    if (View.isAccessibilityDataSensitive === undefined) {
        console.log("[-] Accessibility data sensitivity APIs require Android 14 (API level 34) or higher.");
        return;
    }

    const MastgTest = Java.use("org.owasp.mastestapp.MastgTest");
    MastgTest.mastgTest.implementation = function () {
        const result = this.mastgTest();
        if (pendingDump !== null) {
            clearTimeout(pendingDump);
        }
        pendingDump = setTimeout(() => {
            pendingDump = null;
            dumpViews();
        }, DUMP_DELAY_MS);
        return result;
    };
});
