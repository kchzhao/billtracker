package com.example.billtracker.bill;
/*
package com.example.billtracker.bill; is the file’s address. It must match the
folder path, which is why the “wrong folder” errors earlier mattered.
public means other classes can use it.
enum is a type with a fixed list of allowed values. You could store the repeat
rule as the text "MONTHLY", but then a typo like "MONTHY" would compile and break
at runtime. With an enum, a typo is a compile error, and your IDE autocompletes the options.
 */
public enum RepeatRule {
    NONE, WEEKLY, MONTHLY, QUARTERLY, YEARLY
}
