package io.mayasoft.renpy.lexer;

import com.intellij.lexer.FlexLexer;
import com.intellij.psi.tree.IElementType;

%%

%class RenPyHighlightingLexer
%public
%implements FlexLexer
%unicode
%function advance
%type IElementType
%state DQ SQ BQ TRIPLE_DQ TRIPLE_SQ TRIPLE_BQ

NAME = [a-zA-Z_\u0080-\uFEFE\uFF00-\uFFFF][a-zA-Z_0-9\u0080-\uFEFE\uFF00-\uFFFF]*

%%

<YYINITIAL> {
    "label"          { return RenPyTypes.LABEL; }
    "if"             { return RenPyTypes.IF; }
    "elif"           { return RenPyTypes.ELIF; }
    "while"          { return RenPyTypes.WHILE; }
    "return"         { return RenPyTypes.RETURN; }
    "menu"           { return RenPyTypes.MENU; }
    "jump"           { return RenPyTypes.JUMP; }
    "call"           { return RenPyTypes.CALL; }
    "screen"         { return RenPyTypes.SCREEN; }
    "transform"      { return RenPyTypes.TRANSFORM; }
    "translate"      { return RenPyTypes.TRANSLATE; }
    "strings"        { return RenPyTypes.STRINGS; }
    "style"          { return RenPyTypes.STYLE; }
    "old"            { return RenPyTypes.OLD; }
    "new"            { return RenPyTypes.NEW; }
    "init"           { return RenPyTypes.INIT; }
    "python"         { return RenPyTypes.PYTHON; }
    "define"         { return RenPyTypes.DEFINE; }
    "default"        { return RenPyTypes.DEFAULT; }
    "pass"           { return RenPyTypes.PASS; }
    "scene"          { return RenPyTypes.SCENE; }
    "show"           { return RenPyTypes.SHOW; }
    "hide"           { return RenPyTypes.HIDE; }
    "with"           { return RenPyTypes.WITH; }
    "image"          { return RenPyTypes.IMAGE; }
    "play"           { return RenPyTypes.PLAY; }
    "stop"           { return RenPyTypes.STOP; }
    "queue"          { return RenPyTypes.QUEUE; }
    "voice"          { return RenPyTypes.VOICE; }
    "at"             { return RenPyTypes.AT; }
    ":"              { return RenPyTypes.COLON; }
    [rR]?\"\"\"     { yybegin(TRIPLE_DQ); return RenPyTypes.STRING; }
    [rR]?\'\'\'      { yybegin(TRIPLE_SQ); return RenPyTypes.STRING; }
    [rR]?\`\`\`      { yybegin(TRIPLE_BQ); return RenPyTypes.STRING; }
    [rR]?\"          { yybegin(DQ); return RenPyTypes.STRING; }
    [rR]?\'           { yybegin(SQ); return RenPyTypes.STRING; }
    [rR]?\`           { yybegin(BQ); return RenPyTypes.STRING; }
    {NAME}            { return RenPyTypes.IDENTIFIER; }
    "#"[^\r\n]*       { return RenPyTypes.COMMENT; }
    [ \t\r\n]+       { return RenPyTypes.WHITE_SPACE; }
    \uFEFF            { return RenPyTypes.WHITE_SPACE; }
    [^]               { return RenPyTypes.BAD_CHARACTER; }
}

<DQ> {
    \"                { yybegin(YYINITIAL); return RenPyTypes.STRING; }
    [^\"\\]+          { return RenPyTypes.STRING; }
}
<SQ> {
    \'                { yybegin(YYINITIAL); return RenPyTypes.STRING; }
    [^\'\\]+          { return RenPyTypes.STRING; }
}
<BQ> {
    \`                { yybegin(YYINITIAL); return RenPyTypes.STRING; }
    [^\`\\]+          { return RenPyTypes.STRING; }
}
<TRIPLE_DQ> {
    \"\"\"           { yybegin(YYINITIAL); return RenPyTypes.STRING; }
    [^\"\\]+          { return RenPyTypes.STRING; }
    \"                { return RenPyTypes.STRING; }
}
<TRIPLE_SQ> {
    \'\'\'            { yybegin(YYINITIAL); return RenPyTypes.STRING; }
    [^\'\\]+          { return RenPyTypes.STRING; }
    \'                { return RenPyTypes.STRING; }
}
<TRIPLE_BQ> {
    \`\`\`            { yybegin(YYINITIAL); return RenPyTypes.STRING; }
    [^\`\\]+          { return RenPyTypes.STRING; }
    \`                { return RenPyTypes.STRING; }
}
<DQ,SQ,BQ,TRIPLE_DQ,TRIPLE_SQ,TRIPLE_BQ> {
    \\[^]             { return RenPyTypes.STRING; }
    \\                { return RenPyTypes.STRING; }
}
