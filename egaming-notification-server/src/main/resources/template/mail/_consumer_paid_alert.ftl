<#include "../layout/header.ftl">

<tr>
    <td class="container-padding content" align="left">
        <br>

        <div class="title">Document  Purchase Notification</div>
        <br>

        <div class="body-text">

            <br/>
            <span>Dear ${headers.firstName},</span>
            <br/>
            <br/>
        ${headers.consumerName} paid  ₦ ${headers.paidAmount} for ${headers.billName}.
            Please click on the URL below to login to your account
            <br/>
            <br/>
            <a class="btn btn-primary"
               href="${headers.mainAppUrl}/login.srf"
               target="_top">
                Login
            </a>
            <br/>
            <br/>

            <p/>
            <p/>

            Thank you.

        <#include "../layout/signature.ftl">

        </div>


    </td>
</tr>

<#include "../layout/footer.ftl">