<#include "../layout/header.ftl">

<tr>
    <td class="container-padding content" align="left">
        <br>

        <div class="title">Billsnpay Transaction notification</div>
        <br>

        <div class="body-text">

            <br/>
            <span>Dear ${headers.firstName},</span>
            <br/>
            <br/>
        ${headers.consumerName} paid  ₦ ${headers.paidAmount} for ${headers.billName}.


            <p/>
            <p/>

            auto generated mail by system.

        <#include "../layout/signature.ftl">

        </div>


    </td>
</tr>

<#include "../layout/footer.ftl">