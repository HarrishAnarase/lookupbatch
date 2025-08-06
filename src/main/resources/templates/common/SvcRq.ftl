<#ftl output_format="XML">
<#setting number_format="computer">

<SvcRq>
    <ChannelId>${data.channelId}</ChannelId>
    <SvcCode>${data.svcCode}</SvcCode>
    <SvcRqId>${data.svcRqId}</SvcRqId>
    <TimeoutPeriod>${data.timeoutPeriod}</TimeoutPeriod>
    <ErrRecoveryReversal>${data.errRecoveryReversal}</ErrRecoveryReversal>
    <BusinessDrivenReversal>${data.businessDrivenReversal}</BusinessDrivenReversal>
    <MQExpPeriod>${data.mqExpPeriod}</MQExpPeriod>

    <#-- Optional dynamic includes (currently commented) -->
    <#-- 
    <#if includes??>
        <#list includes as x>
            <#include x>
        </#list>
    </#if>
    -->
</SvcRq>
