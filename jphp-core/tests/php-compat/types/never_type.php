<?php

function abortOperation(): never
{
    throw new RuntimeException('stopped');
}

function accidentalFallthrough(): never
{
}

try {
    abortOperation();
} catch (RuntimeException $error) {
    echo "thrown\n";
}

try {
    accidentalFallthrough();
} catch (TypeError $error) {
    echo "fallthrough-error\n";
}

$type = (new ReflectionFunction('abortOperation'))->getReturnType();
echo $type->getName(), ':', $type->allowsNull() ? 'nullable' : 'not-nullable', ':', $type->isBuiltin() ? 'builtin' : 'class', "\n";
