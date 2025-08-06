<#ftl output_format="XML">
<#setting number_format="computer">

<BWH>
${_utils.spaces(8)}${data.channelId}
${_utils.spaces(54)}${_utils.rightPad(data.svcCode, 15)}
${data.bwhErrRecoveryReversal!"Y"}
${data.bwhBusinessDrivenReversal!"Y"}
${_utils.rightPad(data.timeoutPeriod!"60", 3)}
${_utils.rightPad(data.mqMessageExpPeriod!"55", 3)}
${_utils.spaces(330)}
</BWH>
