<script setup>
    import adminApi  from "@/api/admin.js";
    import {ref, reactive, watch, onBeforeUnmount} from "vue";
    //图片上传
    import {Plus} from '@element-plus/icons-vue'
    import {ElMessage, ElMessageBox} from "element-plus";
    //表格数据
    const list = ref([])
    const total = ref(0)
    //分页信息和搜索条件
    const adminQuery = reactive({
        name: '',
        email: '',
        page: 1,
        limit: 10
    })
    /*adminApi.list(adminQuery).then(result => {
        if (result.code == 0) {
            list.value = result.data.list
            total.value = result.data.total
        }
    })*/

    const loadData = () => {
        adminApi.list(adminQuery).then(result => {
            if (result.code == 0) {
                list.value = result.data.records
                total.value = result.data.total
            }
        })
    }
    loadData()

    const onSearch = () => {
        adminQuery.page = 1
        loadData()
    }

    //根据id删除
    const deleteById = (id) => {
        ElMessageBox.confirm(
            '您确认要删除么?',
            '警告',
            {
                confirmButtonText: '确认',
                cancelButtonText: '取消',
                type: 'warning',
                lockScroll: false //防止抖动
            }
        ).then(() => {
            adminApi.deleteById(id).then(result => {
                if (result.code == 0) {
                    ElMessage.success(result.msg)
                    loadData()
                } else {
                    ElMessage.error(result.msg)
                }
            })
        })
    }

    const ids = ref([])
    const handleSelectionChange = (rows) => {
        console.log(rows)
        ids.value = rows.map(row => row.id)
        console.log(ids.value)
    }

    const deleteAll = () => {
        ElMessageBox.confirm(
            '您确认要删除么?',
            '警告',
            {
                confirmButtonText: '确认',
                cancelButtonText: '取消',
                type: 'warning',
                lockScroll: false //防止抖动
            }
        ).then(() => {
            adminApi.deleteAll(ids.value).then(result => {
                if (result.code == 0) {
                    ElMessage.success(result.msg)
                    loadData()
                } else {
                    ElMessage.error(result.msg)
                }
            })
        })
    }

    //添加、 编辑
    const dialogFormVisible = ref(false)
    const admin = ref({})
    const title = ref('')

    const showAddDialog = () => {
        dialogFormVisible.value = true
        title.value = '添加'
        admin.value = {}
    }

    const showUpdateDialog = (id) => {
        dialogFormVisible.value = true
        title.value = '编辑'
        admin.value = {}
        adminApi.selectById(id).then(result => {
            admin.value = result.data
        })
    }
    const addOrUpdate = () => {
        if (admin.value.id) {//编辑
            adminApi.update(admin.value).then(result => {
                if (result.code == 0) {
                    ElMessage.success(result.msg)
                    dialogFormVisible.value = false
                    loadData()
                } else {
                    ElMessage.error(result.msg)
                }
            })
        } else {//添加
            adminApi.add(admin.value).then(result => {
                if (result.code == 0) {
                    ElMessage.success(result.msg)
                    dialogFormVisible.value = false
                    loadData()
                } else {
                    ElMessage.error(result.msg)
                }
            })
        }

    }

    const avatarPreview = ref('')
    let pendingUid
    const resetPreview = () => {
        if (avatarPreview.value) URL.revokeObjectURL(avatarPreview.value)
        avatarPreview.value = ''
        pendingUid = undefined
    }
    watch(dialogFormVisible, visible => {
        if (!visible) resetPreview()
    })
    onBeforeUnmount(resetPreview)
    const previewAvatar = file => {
        if (file.status !== 'ready') return
        resetPreview()
        pendingUid = file.uid
        avatarPreview.value = URL.createObjectURL(file.raw)
    }
    const handleAvatarError = (error, file) => {
        if (file.uid !== pendingUid) return
        resetPreview()
        ElMessage.error('头像上传失败，请重新选择图片')
    }
    const handleAvatarSuccess = (result, uploadFile) => {
        if (uploadFile.uid !== pendingUid) return
        if (result?.code != 0 || !result.data) {
            return handleAvatarError(null, uploadFile)
        }
        admin.value.avatar = result.data
        resetPreview()
    }

    import {useTokenStore} from "@/store/token.js";
    const tokenStore = useTokenStore()
    const headers = ref({
        //在请求头里面携带token传递到后台
        Authorization: tokenStore.token
    })
</script>

<template>
    <el-card class="">
        <template #header>
            <div class="header">
                <el-button type="primary" @click="showAddDialog">添加</el-button>
                <el-button type="primary" @click="deleteAll">批量删除</el-button>
            </div>
        </template>
        <el-form :inline="true">
            <el-form-item label="名字">
                <el-input v-model="adminQuery.name" placeholder="请输入名字" clearable/>
            </el-form-item>
            <el-form-item label="邮箱">
                <el-input v-model="adminQuery.email" placeholder="请输入邮箱" clearable/>
            </el-form-item>
            <el-form-item>
                <el-button type="primary" @click="onSearch">搜索</el-button>
            </el-form-item>
        </el-form>
        <el-table :data="list" style="width: 100%" ref="multipleTableRef" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="55" />
            <el-table-column fixed prop="id" label="ID"/>
            <el-table-column prop="name" label="名字"/>
            <el-table-column prop="password" label="密码"/>
            <el-table-column prop="phone" label="电话"/>
            <el-table-column prop="email" label="邮箱"/>
            <!-- <el-table-column prop="avatar" label="头像"/>-->
            <el-table-column prop="avatar" label="头像">
                <template #default="scope">
                    <img :src="scope.row.avatar" style="max-height: 40px; max-width: 120px;"/>
                </template>
            </el-table-column>
            <el-table-column fixed="right" label="Operations">
                <template #default="{ row }">
                    <el-button type="primary" @click="showUpdateDialog(row.id)">编辑</el-button>
                    <el-button type="danger" @click="deleteById(row.id)">删除</el-button>
                </template>
            </el-table-column>
        </el-table>
        <el-pagination
            v-model:current-page="adminQuery.page"
            v-model:page-size="adminQuery.limit"
            :page-sizes="[10, 20, 30, 40]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @change="loadData"
            style="margin-top: 20px; justify-content: flex-end"
        />
    </el-card>

    <!--添加、编辑弹出框-->
    <el-dialog v-model="dialogFormVisible" :title="title" width="50%" :lock-scroll="false">
        <el-form :model="admin">
            <el-form-item label="名字" :label-width="60">
                <el-input v-model="admin.name" autocomplete="off" />
            </el-form-item>
            <el-form-item label="密码" :label-width="60">
                <el-input v-model="admin.password" autocomplete="off" />
            </el-form-item>
            <el-form-item label="邮箱" :label-width="60">
                <el-input v-model="admin.email" autocomplete="off" />
            </el-form-item>
            <el-form-item label="手机号" :label-width="60">
                <el-input v-model="admin.phone" autocomplete="off" />
            </el-form-item>
            <el-form-item label="照片" :label-width="60">
                <el-upload
                    class="avatar-uploader"
                    action="/api/upload"
                    :show-file-list="false"
                    :on-success="handleAvatarSuccess"
                    :on-change="previewAvatar"
                    :on-error="handleAvatarError"
                    accept="image/*"
                    :headers="headers"
                >
                    <img v-if="avatarPreview || admin.avatar" :src="avatarPreview || admin.avatar"
                         class="avatar" alt="头像预览" @error="ElMessage.error('图片加载失败，请检查图片地址和访问权限')"/>
                    <el-icon v-else class="avatar-uploader-icon">
                        <Plus/>
                    </el-icon>
                </el-upload>
            </el-form-item>
        </el-form>
        <template #footer>
            <div class="dialog-footer">
                <el-button @click="dialogFormVisible = false">取消</el-button>
                <el-button type="primary" :disabled="!!avatarPreview" @click="addOrUpdate">
                    确认
                </el-button>
            </div>
        </template>
    </el-dialog>
</template>

<style>
    .avatar-uploader .avatar {
        width: 178px;
        height: 178px;
        display: block;
    }
    .avatar-uploader .el-upload {
        border: 1px dashed var(--el-border-color);
        border-radius: 6px;
        cursor: pointer;
        position: relative;
        overflow: hidden;
        transition: var(--el-transition-duration-fast);
    }

    .avatar-uploader .el-upload:hover {
        border-color: var(--el-color-primary);
    }

    .el-icon.avatar-uploader-icon {
        font-size: 28px;
        color: #8c939d;
        width: 178px;
        height: 178px;
        text-align: center;
    }
</style>
