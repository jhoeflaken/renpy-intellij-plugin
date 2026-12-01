package io.mayasoft.renpy.lexer;

import com.intellij.lexer.FlexLexer;
import com.intellij.psi.tree.IElementType;

%%

%class RenPyFlexLexer
%implements FlexLexer
%unicode
%function advance
%type IElementType

NAME = [a-zA-Z_\u0080-\uFEFE\uFF00-\uFFFF][a-zA-Z_0-9\u0080-\uFEFE\uFF00-\uFFFF]*
DQ = [rR]?\"([^\"\\]|\\[^])*\"?
SQ = [rR]?\'([^\'\\]|\\[^])*\'?
BQ = [rR]?\`([^\`\\]|\\[^])*\`?
TDQ = [rR]?\"\"\"([^\"\\]|\\[^]|\"[^\"\\]|\"\"[^\"\\])*(\"\"\"|\"\"|\")?
TSQ = [rR]?\'\'\'([^\'\\]|\\[^]|\'[^\'\\]|\'\'[^\'\\])*(\'\'\'|\'\'|\')?
TBQ = [rR]?\`\`\`([^\`\\]|\\[^]|\`[^\`\\]|\`\`[^\`\\])*(\`\`\`|\`\`|\`)?

%%

"label"             { return RenPyTypes.LABEL; }
"if"                { return RenPyTypes.IF; }
"elif"              { return RenPyTypes.ELIF; }
"while"             { return RenPyTypes.WHILE; }
"return"            { return RenPyTypes.RETURN; }
"menu"              { return RenPyTypes.MENU; }
"jump"              { return RenPyTypes.JUMP; }
"call"              { return RenPyTypes.CALL; }
"screen"            { return RenPyTypes.SCREEN; }
"transform"         { return RenPyTypes.TRANSFORM; }
"translate"         { return RenPyTypes.TRANSLATE; }
"strings"           { return RenPyTypes.STRINGS; }
"style"             { return RenPyTypes.STYLE; }
"old"               { return RenPyTypes.OLD; }
"new"               { return RenPyTypes.NEW; }
"from"              { return RenPyTypes.FROM; }
"pass"              { return RenPyTypes.PASS; }
"expression"        { return RenPyTypes.EXPRESSION; }
"init"              { return RenPyTypes.INIT; }
"python"            { return RenPyTypes.PYTHON; }
"define"            { return RenPyTypes.DEFINE; }
"default"           { return RenPyTypes.DEFAULT; }
"scene"             { return RenPyTypes.SCENE; }
"show"              { return RenPyTypes.SHOW; }
"hide"              { return RenPyTypes.HIDE; }
"with"              { return RenPyTypes.WITH; }
"image"             { return RenPyTypes.IMAGE; }
"play"              { return RenPyTypes.PLAY; }
"stop"              { return RenPyTypes.STOP; }
"queue"             { return RenPyTypes.QUEUE; }
"voice"             { return RenPyTypes.VOICE; }
"at"                { return RenPyTypes.AT; }
"$"                 { return RenPyTypes.DOLLAR; }
":"                 { return RenPyTypes.COLON; }
"."                 { return RenPyTypes.DOT; }
"="                 { return RenPyTypes.EQUALS; }
"("                 { return RenPyTypes.LPAREN; }
")"                 { return RenPyTypes.RPAREN; }
{TDQ}|{TSQ}|{TBQ}|{DQ}|{SQ}|{BQ} { return RenPyTypes.STRING; }
{NAME}              { return RenPyTypes.IDENTIFIER; }
[+-]?[0-9]+         { return RenPyTypes.NUMBER; }
"#"[^\r\n]*         { return RenPyTypes.COMMENT; }
[ \t\r\n]+          { return RenPyTypes.WHITE_SPACE; }
\uFEFF              { return RenPyTypes.WHITE_SPACE; }
[^]                 { return RenPyTypes.BAD_CHARACTER; }
