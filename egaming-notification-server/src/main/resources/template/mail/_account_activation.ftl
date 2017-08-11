<#include "../layout/header.ftl">

<tr>
    <td class="container-padding content" align="left">
        <br>

        <div class="title">Account Activation</div>

        <div class="body-text">

            <br/>
            <span>Dear ${headers.firstName},</span>
            <br/>
            <br/>

            An LDCIP account, <strong>${headers.userName}</strong> has been created for you. To activate it,
            please click on the link below

            <br/>
            <br/>
            <a class="btn btn-primary"
               href="${headers.mainAppUrl}/ss/complete-registration?token=${headers.token}"
               target="_top">
                Activate Account
            </a>
            <br/>
            <br/>

            <p/>
            <p/>

            Welcome to the Lagos State Safety Commission program (Lagos DCIP).

        <#include "../layout/signature.ftl">

        </div>


    </td>
</tr>

<#include "../layout/footer.ftl">