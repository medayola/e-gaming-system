<#include "../layout/header.ftl">

<tr>
    <td class="container-padding content" align="left">
        <br>

        <div class="title">New Bill Notification</div>
        <br>

        <div class="body-text">

            <br/>
            <span>Dear ${headers.firstName},</span>
            <br/>
            <br/>
            ${headers.billerName} just added a new bill to your account. Please click on the URL below to view bill
            <br/>
            <br/>

            <a class="btn btn-primary"
               href="${headers.mainAppUrl}/quickpay.srf?billRef=${headers.billRef}"
               target="_top">
                View bill
            </a>
            <br/>
            <br/>

            <p/>
            <p/>

            Thanks for choosing Billsnpay.

        <#include "../layout/signature.ftl">

        </div>


    </td>
</tr>

<#include "../layout/footer.ftl">