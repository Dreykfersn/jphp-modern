<?php

class MixedBox
{
    public mixed $value;
}

function mixed_identity(mixed $value): mixed
{
    return $value;
}

$box = new MixedBox();
$box->value = null;
echo mixed_identity('text'), ':', $box->value === null ? 'null' : 'value', "\n";

$propertyType = (new ReflectionProperty(MixedBox::class, 'value'))->getType();
$function = new ReflectionFunction('mixed_identity');
$parameterType = $function->getParameters()[0]->getType();
$returnType = $function->getReturnType();
echo (string) $propertyType, ':', $propertyType->allowsNull() ? 'nullable' : 'strict', "\n";
echo (string) $parameterType, ':', $parameterType->allowsNull() ? 'nullable' : 'strict', "\n";
echo (string) $returnType, ':', $returnType->allowsNull() ? 'nullable' : 'strict', "\n";
