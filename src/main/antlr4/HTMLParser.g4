parser grammar HTMLParser;

@header {
    package com.compiler.generated;
}

options {
    tokenVocab = HTMLLexer;
}

htmlDocument
    : (htmlElement | TEXT)* EOF
    ;

htmlElement
    : openTag htmlContent* closeTag
    | selfClosingTag
    ;

htmlContent
    : htmlElement
    | TEXT
    ;

openTag
    : TAG_OPEN ATTRIBUTE_NAME attribute* TAG_CLOSE
    ;

closeTag
    : CLOSE_TAG ATTRIBUTE_NAME TAG_CLOSE
    ;

selfClosingTag
    : TAG_OPEN ATTRIBUTE_NAME attribute* SELF_CLOSE
    ;

attribute
    : ATTRIBUTE_NAME (EQUALS STRING_VALUE)?
    ;
