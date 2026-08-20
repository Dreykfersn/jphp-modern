<?php

function require_value(?string $value): string
{
    return $value ?? throw new RuntimeException('missing');
}

echo require_value('present'), "\n";

try {
    require_value(null);
} catch (RuntimeException $error) {
    echo $error->getMessage(), "\n";
}

$enabled = true;
echo $enabled ? 'enabled' : throw new RuntimeException('disabled'), "\n";

try {
    strlen(throw new RuntimeException('argument'));
} catch (RuntimeException $error) {
    echo $error->getMessage(), "\n";
}
