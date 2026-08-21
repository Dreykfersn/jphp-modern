<?php

class NoDocumentation
{
    public const VALUE = 1;
    public $property;

    public function method(): void
    {
    }
}

function noDocumentation(): void
{
}

/** documented function */
function documented(): void
{
}

var_dump((new ReflectionClass(NoDocumentation::class))->getDocComment());
var_dump((new ReflectionMethod(NoDocumentation::class, 'method'))->getDocComment());
var_dump((new ReflectionFunction('noDocumentation'))->getDocComment());
var_dump((new ReflectionFunction(function (): void {}))->getDocComment());
var_dump((new ReflectionProperty(NoDocumentation::class, 'property'))->getDocComment());
var_dump((new ReflectionClassConstant(NoDocumentation::class, 'VALUE'))->getDocComment());
var_dump(strpos((new ReflectionFunction('documented'))->getDocComment(), 'documented function') !== false);
