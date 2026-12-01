package io.mayasoft.renpy.proof;

import com.intellij.lexer.FlexLexer;
import com.intellij.psi.tree.IElementType;
import io.mayasoft.renpy.lexer.RenPyTypes;

%%

%class ProofFlexLexer
%implements FlexLexer
%unicode
%function advance
%type IElementType

%%

"label"                         { return RenPyTypes.LABEL; }
"if"                            { return RenPyTypes.IF; }
"return"                        { return RenPyTypes.RETURN; }
"pass"                          { return RenPyTypes.PASS; }
":"                             { return RenPyTypes.COLON; }
[a-zA-Z_][a-zA-Z_0-9]*         { return RenPyTypes.IDENTIFIER; }
[ \t\r\n]+                      { return RenPyTypes.WHITE_SPACE; }
[^]                             { return RenPyTypes.BAD_CHARACTER; }
